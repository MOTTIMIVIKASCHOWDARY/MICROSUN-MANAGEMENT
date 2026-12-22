const fs = require('fs');
const path = require('path');

const model = JSON.parse(fs.readFileSync(path.join(__dirname, 'planter_mlp_model.json'), 'utf8'));

// 1. Web JS Engine
const jsContent = `/**
 * MICROSUN PLANTER AI — Offline Multi-Task MLP Neural Network Engine
 * Model: ${model.modelName} (${model.architecture})
 * Train Class Acc: ${model.trainAccuracyPct}% | Held-Out Test Acc: ${model.testAccuracyPct}% | Score R²: ${model.testScoreR2}
 */
(function (global) {
    const MODEL = ${JSON.stringify(model)};

    function sigmoid(z) {
        return 1.0 / (1.0 + Math.exp(-Math.max(-30, Math.min(30, z))));
    }

    function predict(features) {
        const t0 = (typeof performance !== 'undefined' ? performance.now() : Date.now());
        const D = MODEL.mean.length;
        const H = MODEL.b1.length;
        const C = MODEL.bcls.length;

        const xn = new Array(D);
        for (let i = 0; i < D; i++) {
            xn[i] = (features[i] - MODEL.mean[i]) / MODEL.std[i];
        }

        const a1 = new Array(H);
        for (let h = 0; h < H; h++) {
            let s = MODEL.b1[h];
            const row = MODEL.W1[h];
            for (let d = 0; d < D; d++) s += row[d] * xn[d];
            a1[h] = s > 0 ? s : 0;
        }

        const logits = new Array(C);
        let maxL = -Infinity;
        for (let c = 0; c < C; c++) {
            let s = MODEL.bcls[c];
            const row = MODEL.Wcls[c];
            for (let h = 0; h < H; h++) s += row[h] * a1[h];
            logits[c] = s;
            if (s > maxL) maxL = s;
        }

        const probs = new Array(C);
        let expSum = 0;
        for (let c = 0; c < C; c++) {
            probs[c] = Math.exp(logits[c] - maxL);
            expSum += probs[c];
        }
        for (let c = 0; c < C; c++) probs[c] /= expSum;

        let bestIdx = 0;
        for (let c = 1; c < C; c++) if (probs[c] > probs[bestIdx]) bestIdx = c;

        let zReg = MODEL.breg;
        for (let h = 0; h < H; h++) zReg += MODEL.Wreg[h] * a1[h];
        const rawScore = Math.round(30.0 + 68.0 * sigmoid(zReg));
        const finalScore = Math.min(98, Math.max(30, rawScore));

        const t1 = (typeof performance !== 'undefined' ? performance.now() : Date.now());
        return {
            predictedClass: MODEL.classes[bestIdx],
            classConfidencePct: Number((probs[bestIdx] * 100).toFixed(1)),
            score: finalScore,
            probabilities: {
                HIGHLY_SUITABLE: Number((probs[0] * 100).toFixed(1)),
                CONDITIONAL_MODERATE: Number((probs[1] * 100).toFixed(1)),
                HIGH_RISK: Number((probs[2] * 100).toFixed(1))
            },
            inferenceTimeMs: Math.max(0.1, Number((t1 - t0).toFixed(2))),
            modelName: MODEL.modelName,
            architecture: MODEL.architecture
        };
    }

    global.PlanterMLEngine = {
        MODEL_INFO: {
            name: MODEL.modelName,
            architecture: MODEL.architecture,
            trainAccuracyPct: MODEL.trainAccuracyPct,
            testAccuracyPct: MODEL.testAccuracyPct,
            testScoreR2: MODEL.testScoreR2
        },
        predict
    };
})(typeof window !== 'undefined' ? window : globalThis);
`;

const jsOut = path.join(__dirname, '..', 'web_app', 'planter_ml_engine.js');
fs.writeFileSync(jsOut, jsContent, 'utf8');
console.log('Generated Web PLANTER ML Engine:', jsOut);

// 2. Android Kotlin Engine
function ktD(v) {
    const s = v.toString();
    return s.includes('.') || s.includes('e') || s.includes('E') ? s : s + '.0';
}
function ktArr(a) { return 'doubleArrayOf(' + a.map(ktD).join(', ') + ')'; }
function ktMat(m) { return 'arrayOf(\n        ' + m.map(ktArr).join(',\n        ') + '\n    )'; }

const ktDir = path.join(__dirname, '..', 'APP', 'android_app', 'app', 'src', 'main', 'java', 'com', 'example', 'microsunmanagement', 'ml');
if (!fs.existsSync(ktDir)) fs.mkdirSync(ktDir, { recursive: true });

const ktContent = `package com.example.microsunmanagement.ml

import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class PlanterMLPrediction(
    val predictedClass: String,
    val classConfidencePct: Double,
    val predictedScore: Int,
    val highlySuitableProbPct: Double,
    val conditionalProbPct: Double,
    val highRiskProbPct: Double,
    val inferenceTimeMs: Double,
    val modelName: String = "${model.modelName}",
    val architecture: String = "${model.architecture}"
)

/**
 * MICROSUN PLANTER AI — Offline Multi-Task MLP Neural Network (${model.architecture})
 * Trained on 3,876 banana variety x Indian state x planting month samples
 * (${model.testAccuracyPct}% test classification accuracy, Score R² = ${model.testScoreR2}).
 */
object PlanterSuitabilityMLModel {

    private val CLASSES = arrayOf(${model.classes.map(c => `"${c}"`).join(', ')})
    private val MEAN = ${ktArr(model.mean)}
    private val STD = ${ktArr(model.std)}
    private val W1: Array<DoubleArray> = ${ktMat(model.W1)}
    private val B1 = ${ktArr(model.b1)}
    private val W_CLS: Array<DoubleArray> = ${ktMat(model.Wcls)}
    private val B_CLS = ${ktArr(model.bcls)}
    private val W_REG = ${ktArr(model.Wreg)}
    private val B_REG = ${ktD(model.breg)}

    private fun sigmoid(z: Double): Double {
        val clamped = max(-30.0, min(30.0, z))
        return 1.0 / (1.0 + exp(-clamped))
    }

    fun predict(features: DoubleArray): PlanterMLPrediction {
        val t0 = System.nanoTime()
        val dCount = MEAN.size
        val hCount = B1.size
        val cCount = B_CLS.size

        val xn = DoubleArray(dCount) { i -> (features[i] - MEAN[i]) / STD[i] }

        val a1 = DoubleArray(hCount) { h ->
            var s = B1[h]
            val row = W1[h]
            for (d in 0 until dCount) s += row[d] * xn[d]
            if (s > 0.0) s else 0.0
        }

        val logits = DoubleArray(cCount)
        var maxL = Double.NEGATIVE_INFINITY
        for (c in 0 until cCount) {
            var s = B_CLS[c]
            val row = W_CLS[c]
            for (h in 0 until hCount) s += row[h] * a1[h]
            logits[c] = s
            if (s > maxL) maxL = s
        }

        val probs = DoubleArray(cCount)
        var expSum = 0.0
        for (c in 0 until cCount) {
            probs[c] = exp(logits[c] - maxL)
            expSum += probs[c]
        }
        for (c in 0 until cCount) probs[c] /= expSum

        var bestIdx = 0
        for (c in 1 until cCount) if (probs[c] > probs[bestIdx]) bestIdx = c

        var zReg = B_REG
        for (h in 0 until hCount) zReg += W_REG[h] * a1[h]
        val score = (30.0 + 68.0 * sigmoid(zReg)).roundToInt().coerceIn(30, 98)

        val elapsedMs = max(0.1, (System.nanoTime() - t0) / 1_000_000.0)
        return PlanterMLPrediction(
            predictedClass = CLASSES[bestIdx],
            classConfidencePct = probs[bestIdx] * 100.0,
            predictedScore = score,
            highlySuitableProbPct = probs[0] * 100.0,
            conditionalProbPct = probs[1] * 100.0,
            highRiskProbPct = probs[2] * 100.0,
            inferenceTimeMs = elapsedMs
        )
    }
}
`;

const ktOut = path.join(ktDir, 'PlanterSuitabilityMLModel.kt');
fs.writeFileSync(ktOut, ktContent, 'utf8');
console.log('Generated Android PLANTER ML Model:', ktOut);
