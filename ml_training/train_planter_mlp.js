/**
 * MICROSUN PLANTER AI — Supervised Multi-Task MLP Trainer
 * Input: 12 Tabular Agronomic Features (Rainfall, Temps, Dry Months, Region, Season, Variety Traits)
 * Architecture: 12 -> 24 (ReLU) -> Dual Head:
 *   1) 3-Class Softmax Classification Head (HIGHLY_SUITABLE, CONDITIONAL_MODERATE, HIGH_RISK)
 *   2) Sigmoid-Scaled Regression Head (Suitability Score 30..98)
 */
const fs = require('fs');
const path = require('path');

const CLASSES = ['HIGHLY_SUITABLE', 'CONDITIONAL_MODERATE', 'HIGH_RISK'];
const FEATURE_COLS = [
    'avg_rainfall_mm', 'max_temp_c', 'min_temp_c', 'dry_months_count',
    'is_arid_state', 'planting_month', 'season_match', 'state_match', 'district_match',
    'variety_adaptability', 'variety_heat_sensitive', 'variety_humidity_dependent'
];

const csvText = fs.readFileSync(path.join(__dirname, 'planter_suitability_dataset.csv'), 'utf8').trim();
const lines = csvText.split(/\r?\n/);
const header = lines[0].split(',');
const colIdx = {};
header.forEach((h, i) => { colIdx[h] = i; });

const trainSet = [];
const testSet = [];

for (let i = 1; i < lines.length; i++) {
    const parts = lines[i].split(',');
    const x = FEATURE_COLS.map(c => parseFloat(parts[colIdx[c]]));
    const yCls = CLASSES.indexOf(parts[colIdx['suitability_class']]);
    const yScore = parseFloat(parts[colIdx['suitability_score']]);
    const split = parts[colIdx['split']];
    const item = { x, yCls, yScore };
    if (split === 'train') trainSet.push(item);
    else testSet.push(item);
}

console.log(`Loaded PLANTER AI dataset -> Train: ${trainSet.length}, Test: ${testSet.length}`);

// Seeded PRNG
let seed = 987654321;
function rand() {
    seed = (seed * 1664525 + 1013904223) >>> 0;
    return seed / 4294967296;
}
function randn() {
    return Math.sqrt(-2 * Math.log(Math.max(1e-7, rand()))) * Math.cos(2 * Math.PI * rand());
}

const D = FEATURE_COLS.length; // 12
const H = 24;
const C = CLASSES.length;       // 3

// Fit Z-score standardization strictly on trainSet
const mean = new Array(D).fill(0);
const std = new Array(D).fill(0);
trainSet.forEach(s => s.x.forEach((v, i) => { mean[i] += v; }));
mean.forEach((v, i) => { mean[i] = v / trainSet.length; });
trainSet.forEach(s => s.x.forEach((v, i) => { const d = v - mean[i]; std[i] += d * d; }));
std.forEach((v, i) => { std[i] = Math.max(1e-4, Math.sqrt(v / trainSet.length)); });

function stdVec(x) {
    return x.map((v, i) => (v - mean[i]) / std[i]);
}

function initMat(r, c, scale) {
    return Array.from({ length: r }, () => Array.from({ length: c }, () => randn() * scale));
}

let W1 = initMat(H, D, Math.sqrt(2 / D));
let b1 = new Array(H).fill(0);
let Wcls = initMat(C, H, Math.sqrt(1 / H));
let bcls = new Array(C).fill(0);
let Wreg = new Array(H).fill(0).map(() => randn() * Math.sqrt(1 / H));
let breg = 0;

// Adam states
let mW1 = initMat(H, D, 0), vW1 = initMat(H, D, 0);
let mb1 = new Array(H).fill(0), vb1 = new Array(H).fill(0);
let mWcls = initMat(C, H, 0), vWcls = initMat(C, H, 0);
let mbcls = new Array(C).fill(0), vbcls = new Array(C).fill(0);
let mWreg = new Array(H).fill(0), vWreg = new Array(H).fill(0);
let mbreg = 0, vbreg = 0;

function sigmoid(z) {
    return 1.0 / (1.0 + Math.exp(-Math.max(-30, Math.min(30, z))));
}

function forward(xn) {
    const z1 = new Array(H);
    const a1 = new Array(H);
    for (let h = 0; h < H; h++) {
        let s = b1[h];
        for (let d = 0; d < D; d++) s += W1[h][d] * xn[d];
        z1[h] = s;
        a1[h] = s > 0 ? s : 0;
    }
    const logits = new Array(C);
    let maxL = -Infinity;
    for (let c = 0; c < C; c++) {
        let s = bcls[c];
        for (let h = 0; h < H; h++) s += Wcls[c][h] * a1[h];
        logits[c] = s;
        if (s > maxL) maxL = s;
    }
    const probs = logits.map(l => Math.exp(l - maxL));
    const sumP = probs.reduce((a, b) => a + b, 0);
    for (let c = 0; c < C; c++) probs[c] /= sumP;

    let zReg = breg;
    for (let h = 0; h < H; h++) zReg += Wreg[h] * a1[h];
    const predNorm = sigmoid(zReg); // 0..1 corresponding to score 30..98
    const predScore = 30.0 + 68.0 * predNorm;

    return { z1, a1, probs, predNorm, predScore };
}

function shuffle(arr) {
    for (let i = arr.length - 1; i > 0; i--) {
        const j = Math.floor(rand() * (i + 1));
        [arr[i], arr[j]] = [arr[j], arr[i]];
    }
}

const epochs = 220;
const batchSize = 64;
const lr = 0.008;
const l2 = 0.0004;
const beta1 = 0.9, beta2 = 0.999, eps = 1e-8;
let step = 0;

for (let ep = 1; ep <= epochs; ep++) {
    shuffle(trainSet);
    let totalLoss = 0;

    for (let start = 0; start < trainSet.length; start += batchSize) {
        const end = Math.min(trainSet.length, start + batchSize);
        const bs = end - start;

        const gW1 = initMat(H, D, 0), gb1 = new Array(H).fill(0);
        const gWcls = initMat(C, H, 0), gbcls = new Array(C).fill(0);
        const gWreg = new Array(H).fill(0);
        let gbreg = 0;

        for (let idx = start; idx < end; idx++) {
            const s = trainSet[idx];
            const xn = stdVec(s.x);
            const { z1, a1, probs, predNorm } = forward(xn);
            const targetNorm = (s.yScore - 30.0) / 68.0;

            const ceLoss = -Math.log(Math.max(1e-12, probs[s.yCls]));
            const mseLoss = (predNorm - targetNorm) * (predNorm - targetNorm);
            totalLoss += ceLoss + 2.0 * mseLoss;

            const dLogits = probs.slice();
            dLogits[s.yCls] -= 1.0;

            const dZreg = 4.0 * (predNorm - targetNorm) * predNorm * (1.0 - predNorm);
            gbreg += dZreg;

            const da1 = new Array(H).fill(0);
            for (let c = 0; c < C; c++) {
                gbcls[c] += dLogits[c];
                for (let h = 0; h < H; h++) {
                    gWcls[c][h] += dLogits[c] * a1[h];
                    da1[h] += Wcls[c][h] * dLogits[c];
                }
            }
            for (let h = 0; h < H; h++) {
                gWreg[h] += dZreg * a1[h];
                da1[h] += Wreg[h] * dZreg;
            }
            for (let h = 0; h < H; h++) {
                if (z1[h] > 0) {
                    gb1[h] += da1[h];
                    for (let d = 0; d < D; d++) gW1[h][d] += da1[h] * xn[d];
                }
            }
        }

        step++;
        const bc1 = 1 - Math.pow(beta1, step);
        const bc2 = 1 - Math.pow(beta2, step);

        for (let c = 0; c < C; c++) {
            const gb = gbcls[c] / bs;
            mbcls[c] = beta1 * mbcls[c] + (1 - beta1) * gb;
            vbcls[c] = beta2 * vbcls[c] + (1 - beta2) * gb * gb;
            bcls[c] -= lr * (mbcls[c] / bc1) / (Math.sqrt(vbcls[c] / bc2) + eps);
            for (let h = 0; h < H; h++) {
                const gw = gWcls[c][h] / bs + l2 * Wcls[c][h];
                mWcls[c][h] = beta1 * mWcls[c][h] + (1 - beta1) * gw;
                vWcls[c][h] = beta2 * vWcls[c][h] + (1 - beta2) * gw * gw;
                Wcls[c][h] -= lr * (mWcls[c][h] / bc1) / (Math.sqrt(vWcls[c][h] / bc2) + eps);
            }
        }

        const gbr = gbreg / bs;
        mbreg = beta1 * mbreg + (1 - beta1) * gbr;
        vbreg = beta2 * vbreg + (1 - beta2) * gbr * gbr;
        breg -= lr * (mbreg / bc1) / (Math.sqrt(vbreg / bc2) + eps);
        for (let h = 0; h < H; h++) {
            const gw = gWreg[h] / bs + l2 * Wreg[h];
            mWreg[h] = beta1 * mWreg[h] + (1 - beta1) * gw;
            vWreg[h] = beta2 * vWreg[h] + (1 - beta2) * gw * gw;
            Wreg[h] -= lr * (mWreg[h] / bc1) / (Math.sqrt(vWreg[h] / bc2) + eps);
        }

        for (let h = 0; h < H; h++) {
            const gb = gb1[h] / bs;
            mb1[h] = beta1 * mb1[h] + (1 - beta1) * gb;
            vb1[h] = beta2 * vb1[h] + (1 - beta2) * gb * gb;
            b1[h] -= lr * (mb1[h] / bc1) / (Math.sqrt(vb1[h] / bc2) + eps);
            for (let d = 0; d < D; d++) {
                const gw = gW1[h][d] / bs + l2 * W1[h][d];
                mW1[h][d] = beta1 * mW1[h][d] + (1 - beta1) * gw;
                vW1[h][d] = beta2 * vW1[h][d] + (1 - beta2) * gw * gw;
                W1[h][d] -= lr * (mW1[h][d] / bc1) / (Math.sqrt(vW1[h][d] / bc2) + eps);
            }
        }
    }

    if (ep === 1 || ep % 55 === 0 || ep === epochs) {
        console.log(`Epoch ${ep}/${epochs} | Joint Loss: ${(totalLoss / trainSet.length).toFixed(4)}`);
    }
}

function evaluate(ds) {
    let correct = 0;
    let absErr = 0;
    let ssRes = 0;
    const meanScore = ds.reduce((a, b) => a + b.yScore, 0) / ds.length;
    let ssTot = 0;
    const cm = Array.from({ length: C }, () => new Array(C).fill(0));

    for (const s of ds) {
        const { probs, predScore } = forward(stdVec(s.x));
        let bestIdx = 0;
        for (let c = 1; c < C; c++) if (probs[c] > probs[bestIdx]) bestIdx = c;
        if (bestIdx === s.yCls) correct++;
        cm[s.yCls][bestIdx]++;
        absErr += Math.abs(predScore - s.yScore);
        ssRes += Math.pow(predScore - s.yScore, 2);
        ssTot += Math.pow(s.yScore - meanScore, 2);
    }
    return {
        accPct: (correct / ds.length) * 100,
        mae: absErr / ds.length,
        r2: 1 - (ssRes / ssTot),
        cm,
        total: ds.length
    };
}

const tr = evaluate(trainSet);
const te = evaluate(testSet);
console.log(`\nTrain (n=${tr.total}): Class Acc = ${tr.accPct.toFixed(2)}% | Score MAE = ${tr.mae.toFixed(2)} pts | R² = ${tr.r2.toFixed(4)}`);
console.log(`Test  (n=${te.total}): Class Acc = ${te.accPct.toFixed(2)}% | Score MAE = ${te.mae.toFixed(2)} pts | R² = ${te.r2.toFixed(4)}`);
console.log('Test Confusion Matrix:');
CLASSES.forEach((c, idx) => console.log(`  ${c.padEnd(22)}: [${te.cm[idx].join(', ')}]`));

function rndArr(a) { return a.map(v => Number(v.toFixed(6))); }
function rndMat(m) { return m.map(r => rndArr(r)); }

const model = {
    modelName: 'Microsun-PlanterAI-MultiTaskMLP-v1',
    architecture: '12-24(ReLU)-[3 Softmax + 1 Score Regressor]',
    classes: CLASSES,
    features: FEATURE_COLS,
    trainAccuracyPct: Number(tr.accPct.toFixed(2)),
    testAccuracyPct: Number(te.accPct.toFixed(2)),
    testScoreMAE: Number(te.mae.toFixed(2)),
    testScoreR2: Number(te.r2.toFixed(4)),
    mean: rndArr(mean),
    std: rndArr(std),
    W1: rndMat(W1),
    b1: rndArr(b1),
    Wcls: rndMat(Wcls),
    bcls: rndArr(bcls),
    Wreg: rndArr(Wreg),
    breg: Number(breg.toFixed(6))
};

fs.writeFileSync(path.join(__dirname, 'planter_mlp_model.json'), JSON.stringify(model, null, 2), 'utf8');
console.log('Saved planter_mlp_model.json');
