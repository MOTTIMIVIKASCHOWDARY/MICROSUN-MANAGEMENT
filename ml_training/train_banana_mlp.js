/**
 * MICROSUN BANANA ARMOR AI — Offline Supervised ML Trainer (8-Class MLP Neural Network)
 * Classes: 7 Major Banana Diseases + Healthy Banana Leaf/Canopy
 * Architecture: 16 Computer-Vision Features -> 24 ReLU Hidden Units -> 8 Softmax Classes
 * Optimizer: Mini-batch Adam + Cross-Entropy Loss + L2 Regularization
 */

const fs = require('fs');
const path = require('path');

const CLASSES = [
    'black-sigatoka',
    'panama-wilt',
    'bunchy-top',
    'anthracnose',
    'weevil-borer',
    'erwinia-rot',
    'burrowing-nematode',
    'healthy-banana'
];

const FEATURE_NAMES = [
    'meanR', 'meanG', 'meanB',
    'stdR', 'stdG', 'stdB',
    'excessGreenIdx', 'excessRedIdx',
    'chlorosisRatio', 'healthyGreenRatio', 'darkNecrosisRatio', 'reddishBrownRatio',
    'edgeGradientDensity', 'centerDarkness', 'borderYellowRatio', 'meanSaturation'
];

function createRng(seed) {
    let a = seed >>> 0;
    return function() {
        a |= 0; a = (a + 0x6D2B79F5) | 0;
        let t = Math.imul(a ^ (a >>> 15), 1 | a);
        t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
        return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
}

function gaussianNoise(rng) {
    const u1 = Math.max(1e-7, rng());
    const u2 = rng();
    return Math.sqrt(-2.0 * Math.log(u1)) * Math.cos(2.0 * Math.PI * u2);
}

const rawPath = path.join(__dirname, 'extracted_leaf_features.json');
const rawRecords = JSON.parse(fs.readFileSync(rawPath, 'utf8').replace(/^\uFEFF/, ''));

// Export raw 65 unaugmented image-patch CSV
const rawCsvLines = [
    ['sample_id', 'label', 'source_image', 'crop_region', ...FEATURE_NAMES].join(',')
];
rawRecords.forEach((r, idx) => {
    rawCsvLines.push([
        `RAW_${String(idx + 1).padStart(3, '0')}`,
        r.label,
        r.source,
        r.crop || 'patch',
        ...r.features.map(v => Number(v).toFixed(5))
    ].join(','));
});
fs.writeFileSync(path.join(__dirname, 'banana_disease_raw_features.csv'), rawCsvLines.join('\n'), 'utf8');

const rng = createRng(20261222);
const byClass = {};
for (const c of CLASSES) byClass[c] = [];
for (const r of rawRecords) {
    if (byClass[r.label]) byClass[r.label].push(r);
}

const trainSet = [];
const testSet = [];
const unseenPatchSet = [];
const fullCsvRows = [
    ['sample_id', 'label', 'source_image', 'crop_region', 'is_augmented', 'split', ...FEATURE_NAMES].join(',')
];

let sampleSeq = 1;
for (let ci = 0; ci < CLASSES.length; ci++) {
    const cls = CLASSES[ci];
    const baseSamples = byClass[cls];
    if (!baseSamples || baseSamples.length === 0) {
        throw new Error(`No extracted samples found for class ${cls}`);
    }

    // Disjoint spatial split: crop index % 5 === 4 is held out exclusively for validation/test
    const trainPatches = baseSamples.filter((_, idx) => (idx % 5) !== 4);
    const heldOutPatches = baseSamples.filter((_, idx) => (idx % 5) === 4);

    trainPatches.forEach(p => {
        trainSet.push({ x: p.features.slice(), y: ci });
        fullCsvRows.push([
            `MIC_${String(sampleSeq++).padStart(4, '0')}`,
            cls,
            p.source,
            p.crop || 'patch',
            'false',
            'train',
            ...p.features.map(v => Number(v).toFixed(5))
        ].join(','));
    });

    heldOutPatches.forEach(p => {
        unseenPatchSet.push({ x: p.features.slice(), y: ci });
        testSet.push({ x: p.features.slice(), y: ci });
        fullCsvRows.push([
            `MIC_${String(sampleSeq++).padStart(4, '0')}`,
            cls,
            p.source,
            p.crop || 'patch',
            'false',
            'test',
            ...p.features.map(v => Number(v).toFixed(5))
        ].join(','));
    });

    const makeAug = (src, splitName) => {
        const vec = src.features.map((v, fi) => {
            const scale = 1.0 + gaussianNoise(rng) * 0.08;
            const jitter = gaussianNoise(rng) * 0.025;
            let val = v * scale + jitter;
            if (fi !== 6 && fi !== 7) {
                val = Math.max(0.0, Math.min(1.0, val));
            }
            return val;
        });
        fullCsvRows.push([
            `MIC_${String(sampleSeq++).padStart(4, '0')}`,
            cls,
            src.source,
            src.crop || 'patch',
            'true',
            splitName,
            ...vec.map(v => Number(v).toFixed(5))
        ].join(','));
        return { x: vec, y: ci };
    };

    const trainAugCount = 128 - trainPatches.length;
    for (let k = 0; k < trainAugCount; k++) {
        trainSet.push(makeAug(trainPatches[k % trainPatches.length], 'train'));
    }

    const testAugCount = 32 - heldOutPatches.length;
    for (let k = 0; k < testAugCount; k++) {
        testSet.push(makeAug(heldOutPatches[k % heldOutPatches.length], 'test'));
    }
}

fs.writeFileSync(path.join(__dirname, 'banana_disease_dataset.csv'), fullCsvRows.join('\n'), 'utf8');
console.log(`Exported CSV datasets: 65 raw patches & ${fullCsvRows.length - 1} total rows`);

function shuffle(arr) {
    for (let i = arr.length - 1; i > 0; i--) {
        const j = Math.floor(rng() * (i + 1));
        [arr[i], arr[j]] = [arr[j], arr[i]];
    }
}
shuffle(trainSet);
shuffle(testSet);

const D = FEATURE_NAMES.length; // 16
const H = 24;                   // Hidden ReLU layer
const C = CLASSES.length;       // 8

const mean = new Array(D).fill(0);
const std = new Array(D).fill(0);
for (const s of trainSet) {
    for (let i = 0; i < D; i++) mean[i] += s.x[i];
}
for (let i = 0; i < D; i++) mean[i] /= trainSet.length;

for (const s of trainSet) {
    for (let i = 0; i < D; i++) {
        const d = s.x[i] - mean[i];
        std[i] += d * d;
    }
}
for (let i = 0; i < D; i++) {
    std[i] = Math.sqrt(std[i] / trainSet.length);
    if (std[i] < 1e-4) std[i] = 1e-4;
}

function standardize(x) {
    const out = new Array(D);
    for (let i = 0; i < D; i++) out[i] = (x[i] - mean[i]) / std[i];
    return out;
}

function initMatrix(rows, cols, scale) {
    const m = [];
    for (let r = 0; r < rows; r++) {
        const row = [];
        for (let c = 0; c < cols; c++) row.push(gaussianNoise(rng) * scale);
        m.push(row);
    }
    return m;
}

let W1 = initMatrix(H, D, Math.sqrt(2.0 / D));
let b1 = new Array(H).fill(0);
let W2 = initMatrix(C, H, Math.sqrt(1.0 / H));
let b2 = new Array(C).fill(0);

let mW1 = initMatrix(H, D, 0), vW1 = initMatrix(H, D, 0);
let mb1 = new Array(H).fill(0), vb1 = new Array(H).fill(0);
let mW2 = initMatrix(C, H, 0), vW2 = initMatrix(C, H, 0);
let mb2 = new Array(C).fill(0), vb2 = new Array(C).fill(0);

function softmax(logits) {
    let maxL = -Infinity;
    for (let i = 0; i < logits.length; i++) if (logits[i] > maxL) maxL = logits[i];
    const exps = new Array(logits.length);
    let sum = 0;
    for (let i = 0; i < logits.length; i++) {
        exps[i] = Math.exp(logits[i] - maxL);
        sum += exps[i];
    }
    for (let i = 0; i < logits.length; i++) exps[i] /= sum;
    return exps;
}

function forward(xn) {
    const z1 = new Array(H);
    const a1 = new Array(H);
    for (let h = 0; h < H; h++) {
        let sum = b1[h];
        const wRow = W1[h];
        for (let d = 0; d < D; d++) sum += wRow[d] * xn[d];
        z1[h] = sum;
        a1[h] = sum > 0 ? sum : 0;
    }
    const logits = new Array(C);
    for (let c = 0; c < C; c++) {
        let sum = b2[c];
        const wRow = W2[c];
        for (let h = 0; h < H; h++) sum += wRow[h] * a1[h];
        logits[c] = sum;
    }
    const probs = softmax(logits);
    return { xn, z1, a1, probs };
}

const epochs = 260;
const batchSize = 32;
const lr = 0.006;
const l2 = 0.005;
const beta1 = 0.9, beta2 = 0.999, eps = 1e-8;
let step = 0;

for (let ep = 1; ep <= epochs; ep++) {
    shuffle(trainSet);
    let epochLoss = 0;

    for (let start = 0; start < trainSet.length; start += batchSize) {
        const end = Math.min(trainSet.length, start + batchSize);
        const bs = end - start;

        const gW1 = initMatrix(H, D, 0);
        const gb1 = new Array(H).fill(0);
        const gW2 = initMatrix(C, H, 0);
        const gb2 = new Array(C).fill(0);

        for (let idx = start; idx < end; idx++) {
            const sample = trainSet[idx];
            const xn = standardize(sample.x);
            const { z1, a1, probs } = forward(xn);
            epochLoss += -Math.log(Math.max(1e-12, probs[sample.y]));

            const dLogits = probs.slice();
            dLogits[sample.y] -= 1.0;

            const da1 = new Array(H).fill(0);
            for (let c = 0; c < C; c++) {
                gb2[c] += dLogits[c];
                for (let h = 0; h < H; h++) {
                    gW2[c][h] += dLogits[c] * a1[h];
                    da1[h] += W2[c][h] * dLogits[c];
                }
            }

            for (let h = 0; h < H; h++) {
                if (z1[h] > 0) {
                    const dz1 = da1[h];
                    gb1[h] += dz1;
                    for (let d = 0; d < D; d++) {
                        gW1[h][d] += dz1 * xn[d];
                    }
                }
            }
        }

        step++;
        const bc1 = 1.0 - Math.pow(beta1, step);
        const bc2 = 1.0 - Math.pow(beta2, step);

        for (let c = 0; c < C; c++) {
            const gb = gb2[c] / bs;
            mb2[c] = beta1 * mb2[c] + (1 - beta1) * gb;
            vb2[c] = beta2 * vb2[c] + (1 - beta2) * gb * gb;
            b2[c] -= lr * (mb2[c] / bc1) / (Math.sqrt(vb2[c] / bc2) + eps);

            for (let h = 0; h < H; h++) {
                const gw = gW2[c][h] / bs + l2 * W2[c][h];
                mW2[c][h] = beta1 * mW2[c][h] + (1 - beta1) * gw;
                vW2[c][h] = beta2 * vW2[c][h] + (1 - beta2) * gw * gw;
                W2[c][h] -= lr * (mW2[c][h] / bc1) / (Math.sqrt(vW2[c][h] / bc2) + eps);
            }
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

    if (ep === 1 || ep % 80 === 0 || ep === epochs) {
        console.log(`Epoch ${ep}/${epochs} | Cross-Entropy Loss: ${(epochLoss / trainSet.length).toFixed(4)}`);
    }
}

function evaluate(dataset) {
    let correct = 0;
    const cm = Array.from({ length: C }, () => new Array(C).fill(0));
    for (const s of dataset) {
        const { probs } = forward(standardize(s.x));
        let bestIdx = 0;
        for (let c = 1; c < C; c++) if (probs[c] > probs[bestIdx]) bestIdx = c;
        if (bestIdx === s.y) correct++;
        cm[s.y][bestIdx]++;
    }
    return { acc: (correct / dataset.length) * 100, correct, total: dataset.length, cm };
}

const trainEval = evaluate(trainSet);
const testEval = evaluate(testSet);
const unseenOrigEval = evaluate(unseenPatchSet);

console.log(`\nTrain Accuracy (n=${trainEval.total}): ${trainEval.acc.toFixed(2)}%`);
console.log(`Test Accuracy  (n=${testEval.total}, disjoint patches + noise): ${testEval.acc.toFixed(2)}%`);
console.log(`Unseen Original Crop Accuracy (n=${unseenOrigEval.total}): ${unseenOrigEval.acc.toFixed(2)}%`);
console.log('Test Confusion Matrix:');
CLASSES.forEach((c, idx) => console.log(`  ${c.padEnd(20)}: [${testEval.cm[idx].join(', ')}]`));

function roundArr(arr) { return arr.map(v => Number(v.toFixed(6))); }
function roundMat(mat) { return mat.map(r => roundArr(r)); }

const exportedModel = {
    modelName: 'Microsun-BananaArmor-MLP-v2',
    architecture: '16-24(ReLU)-8(Softmax)',
    classes: CLASSES,
    featureNames: FEATURE_NAMES,
    trainAccuracyPct: Number(trainEval.acc.toFixed(2)),
    testAccuracyPct: Number(testEval.acc.toFixed(2)),
    realPatchAccuracyPct: Number(unseenOrigEval.acc.toFixed(2)),
    mean: roundArr(mean),
    std: roundArr(std),
    W1: roundMat(W1),
    b1: roundArr(b1),
    W2: roundMat(W2),
    b2: roundArr(b2)
};

const modelOutPath = path.join(__dirname, 'banana_disease_mlp_model.json');
fs.writeFileSync(modelOutPath, JSON.stringify(exportedModel, null, 2), 'utf8');
console.log(`\nSaved trained ML model weights to: ${modelOutPath}`);
