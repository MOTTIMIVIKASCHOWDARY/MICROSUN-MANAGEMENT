/**
 * Generates synchronized Web (JS) and Android (Kotlin) on-device ML inference engines
 * from the trained Microsun-BananaArmor-MLP-v1 weights.
 */
const fs = require('fs');
const path = require('path');

const model = JSON.parse(fs.readFileSync(path.join(__dirname, 'banana_disease_mlp_model.json'), 'utf8'));

// 1. Generate Web App JS Engine: web_app/banana_ml_engine.js
const jsContent = `/**
 * MICROSUN BANANA ARMOR AI — Offline On-Device Machine Learning Engine
 * Model: ${model.modelName} (${model.architecture})
 * Train Accuracy: ${model.trainAccuracyPct}% | Disjoint Test Accuracy: ${model.testAccuracyPct}%
 * Zero External API Dependency — 100% Client-Side Computer Vision + Neural Network Inference
 */
(function (global) {
    const MODEL = ${JSON.stringify(model)};

    function computeFeaturesFromRgba(rgba, width, height) {
        const N = width * height;
        let sumR = 0, sumG = 0, sumB = 0;
        let sumR2 = 0, sumG2 = 0, sumB2 = 0;
        let sumSat = 0;
        let chlorosis = 0, healthyGreen = 0, darkNecrosis = 0, reddishBrown = 0;
        let centerDark = 0, centerN = 0, borderYellow = 0, borderN = 0;
        const luma = new Float64Array(N);

        for (let y = 0; y < height; y++) {
            for (let x = 0; x < width; x++) {
                const idx = (y * width + x) * 4;
                const r = rgba[idx] / 255.0;
                const g = rgba[idx + 1] / 255.0;
                const b = rgba[idx + 2] / 255.0;

                sumR += r; sumG += g; sumB += b;
                sumR2 += r * r; sumG2 += g * g; sumB2 += b * b;

                const max = Math.max(r, g, b);
                const min = Math.min(r, g, b);
                const delta = max - min;
                const val = max;
                const sat = max > 0.0001 ? delta / max : 0.0;
                let hue = 0.0;
                if (delta > 0.0001) {
                    if (max === r) hue = 60.0 * (((g - b) / delta) % 6.0);
                    else if (max === g) hue = 60.0 * (((b - r) / delta) + 2.0);
                    else hue = 60.0 * (((r - g) / delta) + 4.0);
                    if (hue < 0) hue += 360.0;
                }

                sumSat += sat;
                luma[y * width + x] = 0.299 * r + 0.587 * g + 0.114 * b;

                const isYellow = (hue >= 35.0 && hue <= 72.0 && sat > 0.22 && val > 0.32);
                const isGreen = (hue > 72.0 && hue <= 165.0 && sat > 0.18 && val > 0.18);
                const isDark = (val < 0.32);
                const isRedBr = (((hue >= 0.0 && hue < 35.0) || hue >= 330.0) && sat > 0.20 && val >= 0.18 && val < 0.78);

                if (isYellow) chlorosis++;
                if (isGreen) healthyGreen++;
                if (isDark) darkNecrosis++;
                if (isRedBr) reddishBrown++;

                const inCenter = (x >= 32 && x < 96 && y >= 32 && y < 96);
                if (inCenter) {
                    centerN++;
                    if (isDark) centerDark++;
                } else {
                    borderN++;
                    if (isYellow) borderYellow++;
                }
            }
        }

        let edgeSum = 0.0;
        for (let y = 1; y < height - 1; y++) {
            for (let x = 1; x < width - 1; x++) {
                const gx = Math.abs(luma[y * width + (x + 1)] - luma[y * width + (x - 1)]);
                const gy = Math.abs(luma[(y + 1) * width + x] - luma[(y - 1) * width + x]);
                edgeSum += (gx + gy) * 0.5;
            }
        }

        const meanR = sumR / N, meanG = sumG / N, meanB = sumB / N;
        const stdR = Math.sqrt(Math.max(0.0, (sumR2 / N) - (meanR * meanR)));
        const stdG = Math.sqrt(Math.max(0.0, (sumG2 / N) - (meanG * meanG)));
        const stdB = Math.sqrt(Math.max(0.0, (sumB2 / N) - (meanB * meanB)));
        const exG = (2.0 * meanG - meanR - meanB + 2.0) / 4.0;
        const exR = (1.4 * meanR - meanG + 1.0) / 2.4;

        return [
            meanR, meanG, meanB,
            stdR, stdG, stdB,
            exG, exR,
            chlorosis / N,
            healthyGreen / N,
            darkNecrosis / N,
            reddishBrown / N,
            edgeSum / ((width - 2) * (height - 2)),
            centerDark / Math.max(1, centerN),
            borderYellow / Math.max(1, borderN),
            sumSat / N
        ];
    }

    function predictFromFeatureVector(rawFeatures) {
        const t0 = (typeof performance !== 'undefined' ? performance.now() : Date.now());
        const D = MODEL.mean.length;
        const H = MODEL.b1.length;
        const C = MODEL.b2.length;

        // 1. Z-Score Standardization & Out-of-Distribution (OOD) RMS Z-distance
        const xn = new Array(D);
        let zSqSum = 0;
        for (let i = 0; i < D; i++) {
            const z = (rawFeatures[i] - MODEL.mean[i]) / MODEL.std[i];
            xn[i] = z;
            zSqSum += z * z;
        }
        const rmsZDist = Math.sqrt(zSqSum / D);

        // 2. Hidden Layer (Dense + ReLU)
        const a1 = new Array(H);
        for (let h = 0; h < H; h++) {
            let sum = MODEL.b1[h];
            const row = MODEL.W1[h];
            for (let d = 0; d < D; d++) sum += row[d] * xn[d];
            a1[h] = sum > 0 ? sum : 0;
        }

        // 3. Output Layer Logits + Softmax Probabilities
        const logits = new Array(C);
        let maxL = -Infinity;
        for (let c = 0; c < C; c++) {
            let sum = MODEL.b2[c];
            const row = MODEL.W2[c];
            for (let h = 0; h < H; h++) sum += row[h] * a1[h];
            logits[c] = sum;
            if (sum > maxL) maxL = sum;
        }

        const probs = new Array(C);
        let expSum = 0;
        for (let c = 0; c < C; c++) {
            probs[c] = Math.exp(logits[c] - maxL);
            expSum += probs[c];
        }
        for (let c = 0; c < C; c++) probs[c] /= expSum;

        const ranked = MODEL.classes.map((id, idx) => ({
            diseaseId: id,
            probability: probs[idx]
        })).sort((a, b) => b.probability - a.probability);

        const t1 = (typeof performance !== 'undefined' ? performance.now() : Date.now());
        const top = ranked[0];
        const runnerUp = ranked[1];
        const isOutOfDistribution = (top.probability < 0.55) || (rmsZDist > 5.0);

        return {
            diseaseId: top.diseaseId,
            confidencePct: (top.probability * 100).toFixed(2),
            runnerUpId: runnerUp.diseaseId,
            runnerUpPct: (runnerUp.probability * 100).toFixed(2),
            isOutOfDistribution,
            oodRmsZ: Number(rmsZDist.toFixed(2)),
            probabilities: ranked,
            features: {
                chlorosisPct: (rawFeatures[8] * 100).toFixed(1),
                healthyGreenPct: (rawFeatures[9] * 100).toFixed(1),
                darkNecrosisPct: (rawFeatures[10] * 100).toFixed(1),
                reddishLesionPct: (rawFeatures[11] * 100).toFixed(1),
                edgeTextureDensity: rawFeatures[12].toFixed(3),
                excessGreenIdx: rawFeatures[6].toFixed(3)
            },
            inferenceTimeMs: Math.max(0.2, Number((t1 - t0).toFixed(2))),
            modelName: MODEL.modelName,
            architecture: MODEL.architecture
        };
    }

    async function classifyBananaImageSrc(imgSrc) {
        return new Promise((resolve, reject) => {
            if (!imgSrc) return reject(new Error('No image source'));
            const img = new Image();
            img.onload = function () {
                try {
                    const canvas = document.createElement('canvas');
                    canvas.width = 128;
                    canvas.height = 128;
                    const ctx = canvas.getContext('2d');
                    ctx.drawImage(img, 0, 0, 128, 128);
                    const imgData = ctx.getImageData(0, 0, 128, 128);
                    const features = computeFeaturesFromRgba(imgData.data, 128, 128);
                    const prediction = predictFromFeatureVector(features);
                    resolve(prediction);
                } catch (err) {
                    reject(err);
                }
            };
            img.onerror = function () {
                reject(new Error('Image load failed'));
            };
            img.src = imgSrc;
        });
    }

    global.BananaMLEngine = {
        MODEL_INFO: {
            name: MODEL.modelName,
            architecture: MODEL.architecture,
            trainAccuracyPct: MODEL.trainAccuracyPct,
            testAccuracyPct: MODEL.testAccuracyPct
        },
        computeFeaturesFromRgba,
        predictFromFeatureVector,
        classifyBananaImageSrc
    };
})(typeof window !== 'undefined' ? window : globalThis);
`;

const jsOut = path.join(__dirname, '..', 'web_app', 'banana_ml_engine.js');
fs.writeFileSync(jsOut, jsContent, 'utf8');
console.log('Generated Web ML Engine:', jsOut);

// 2. Generate Android Kotlin Engine: BananaDiseaseMLClassifier.kt
function ktDoubleArray(arr) {
    return 'doubleArrayOf(' + arr.map(v => {
        const s = v.toString();
        return s.includes('.') || s.includes('e') || s.includes('E') ? s : s + '.0';
    }).join(', ') + ')';
}
function ktDoubleMatrix(mat) {
    return 'arrayOf(\n        ' + mat.map(r => ktDoubleArray(r)).join(',\n        ') + '\n    )';
}

const ktDir = path.join(__dirname, '..', 'APP', 'android_app', 'app', 'src', 'main', 'java', 'com', 'example', 'microsunmanagement', 'ml');
if (!fs.existsSync(ktDir)) fs.mkdirSync(ktDir, { recursive: true });

const ktContent = `package com.example.microsunmanagement.ml

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class BananaMLPrediction(
    val diseaseId: String,
    val confidencePct: Double,
    val runnerUpId: String,
    val runnerUpPct: Double,
    val chlorosisPct: Double,
    val healthyGreenPct: Double,
    val darkNecrosisPct: Double,
    val reddishLesionPct: Double,
    val edgeTextureDensity: Double,
    val inferenceTimeMs: Double,
    val isOutOfDistribution: Boolean = false,
    val oodRmsZ: Double = 0.0,
    val modelName: String = "${model.modelName}",
    val architecture: String = "${model.architecture}"
)

/**
 * MICROSUN BANANA ARMOR AI — Offline On-Device Neural Network Classifier (${model.architecture})
 * Trained on banana pathology image features (${model.trainAccuracyPct}% train / ${model.testAccuracyPct}% test accuracy).
 * Runs 100% locally on Android with zero external API calls.
 */
object BananaDiseaseMLClassifier {

    private val CLASSES = arrayOf(${model.classes.map(c => `"${c}"`).join(', ')})

    private val MEAN = ${ktDoubleArray(model.mean)}
    private val STD = ${ktDoubleArray(model.std)}

    private val W1: Array<DoubleArray> = ${ktDoubleMatrix(model.W1)}
    private val B1 = ${ktDoubleArray(model.b1)}

    private val W2: Array<DoubleArray> = ${ktDoubleMatrix(model.W2)}
    private val B2 = ${ktDoubleArray(model.b2)}

    fun extractVisualFeatures(bitmap: Bitmap): DoubleArray {
        val softwareBmp = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
            bitmap.config == Bitmap.Config.HARDWARE
        ) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }
        val scaled = if (softwareBmp.width == 128 && softwareBmp.height == 128) {
            softwareBmp
        } else {
            Bitmap.createScaledBitmap(softwareBmp, 128, 128, true)
        }

        val width = 128
        val height = 128
        val total = width * height
        val pixels = IntArray(total)
        scaled.getPixels(pixels, 0, width, 0, 0, width, height)
        if (scaled !== softwareBmp) scaled.recycle()
        if (softwareBmp !== bitmap) softwareBmp.recycle()

        var sumR = 0.0; var sumG = 0.0; var sumB = 0.0
        var sumR2 = 0.0; var sumG2 = 0.0; var sumB2 = 0.0
        var sumSat = 0.0
        var chlorosis = 0; var healthyGreen = 0; var darkNecrosis = 0; var reddishBrown = 0
        var centerDark = 0; var centerN = 0; var borderYellow = 0; var borderN = 0
        val luma = DoubleArray(total)

        for (y in 0 until height) {
            for (x in 0 until width) {
                val px = pixels[y * width + x]
                val r = ((px ushr 16) and 0xFF) / 255.0
                val g = ((px ushr 8) and 0xFF) / 255.0
                val b = (px and 0xFF) / 255.0

                sumR += r; sumG += g; sumB += b
                sumR2 += r * r; sumG2 += g * g; sumB2 += b * b

                val maxC = max(r, max(g, b))
                val minC = min(r, min(g, b))
                val delta = maxC - minC
                val v = maxC
                val sat = if (maxC > 0.0001) delta / maxC else 0.0
                var hue = 0.0
                if (delta > 0.0001) {
                    hue = when (maxC) {
                        r -> 60.0 * (((g - b) / delta) % 6.0)
                        g -> 60.0 * (((b - r) / delta) + 2.0)
                        else -> 60.0 * (((r - g) / delta) + 4.0)
                    }
                    if (hue < 0.0) hue += 360.0
                }

                sumSat += sat
                luma[y * width + x] = 0.299 * r + 0.587 * g + 0.114 * b

                val isYellow = (hue in 35.0..72.0 && sat > 0.22 && v > 0.32)
                val isGreen = (hue > 72.0 && hue <= 165.0 && sat > 0.18 && v > 0.18)
                val isDark = (v < 0.32)
                val isRedBr = (((hue in 0.0..35.0) || hue >= 330.0) && sat > 0.20 && v >= 0.18 && v < 0.78)

                if (isYellow) chlorosis++
                if (isGreen) healthyGreen++
                if (isDark) darkNecrosis++
                if (isRedBr) reddishBrown++

                val inCenter = (x in 32 until 96 && y in 32 until 96)
                if (inCenter) {
                    centerN++
                    if (isDark) centerDark++
                } else {
                    borderN++
                    if (isYellow) borderYellow++
                }
            }
        }

        var edgeSum = 0.0
        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                val gx = abs(luma[y * width + (x + 1)] - luma[y * width + (x - 1)])
                val gy = abs(luma[(y + 1) * width + x] - luma[(y - 1) * width + x])
                edgeSum += (gx + gy) * 0.5
            }
        }

        val nD = total.toDouble()
        val meanR = sumR / nD; val meanG = sumG / nD; val meanB = sumB / nD
        val stdR = sqrt(max(0.0, (sumR2 / nD) - (meanR * meanR)))
        val stdG = sqrt(max(0.0, (sumG2 / nD) - (meanG * meanG)))
        val stdB = sqrt(max(0.0, (sumB2 / nD) - (meanB * meanB)))
        val exG = (2.0 * meanG - meanR - meanB + 2.0) / 4.0
        val exR = (1.4 * meanR - meanG + 1.0) / 2.4

        return doubleArrayOf(
            meanR, meanG, meanB,
            stdR, stdG, stdB,
            exG, exR,
            chlorosis / nD,
            healthyGreen / nD,
            darkNecrosis / nD,
            reddishBrown / nD,
            edgeSum / ((width - 2) * (height - 2)),
            centerDark / max(1, centerN).toDouble(),
            borderYellow / max(1, borderN).toDouble(),
            sumSat / nD
        )
    }

    fun predictFromFeatures(rawFeatures: DoubleArray, inferenceStartNs: Long = System.nanoTime()): BananaMLPrediction {
        val dCount = MEAN.size
        val hCount = B1.size
        val cCount = B2.size

        val xn = DoubleArray(dCount) { i -> (rawFeatures[i] - MEAN[i]) / STD[i] }
        var zSqSum = 0.0
        for (z in xn) zSqSum += z * z
        val rmsZDist = sqrt(zSqSum / dCount)

        val a1 = DoubleArray(hCount) { h ->
            var sum = B1[h]
            val row = W1[h]
            for (d in 0 until dCount) sum += row[d] * xn[d]
            if (sum > 0.0) sum else 0.0
        }

        val logits = DoubleArray(cCount)
        var maxL = Double.NEGATIVE_INFINITY
        for (c in 0 until cCount) {
            var sum = B2[c]
            val row = W2[c]
            for (h in 0 until hCount) sum += row[h] * a1[h]
            logits[c] = sum
            if (sum > maxL) maxL = sum
        }

        val probs = DoubleArray(cCount)
        var expSum = 0.0
        for (c in 0 until cCount) {
            probs[c] = exp(logits[c] - maxL)
            expSum += probs[c]
        }
        for (c in 0 until cCount) probs[c] /= expSum

        val indices = probs.indices.sortedByDescending { probs[it] }
        val topIdx = indices[0]
        val secondIdx = indices[1]
        val elapsedMs = max(0.2, (System.nanoTime() - inferenceStartNs) / 1_000_000.0)

        val isOod = (probs[topIdx] < 0.55) || (rmsZDist > 5.0)

        return BananaMLPrediction(
            diseaseId = CLASSES[topIdx],
            confidencePct = (probs[topIdx] * 100.0),
            runnerUpId = CLASSES[secondIdx],
            runnerUpPct = (probs[secondIdx] * 100.0),
            chlorosisPct = rawFeatures[8] * 100.0,
            healthyGreenPct = rawFeatures[9] * 100.0,
            darkNecrosisPct = rawFeatures[10] * 100.0,
            reddishLesionPct = rawFeatures[11] * 100.0,
            edgeTextureDensity = rawFeatures[12],
            inferenceTimeMs = elapsedMs,
            isOutOfDistribution = isOod,
            oodRmsZ = rmsZDist
        )
    }

    fun classifyBitmap(bitmap: Bitmap): BananaMLPrediction {
        val t0 = System.nanoTime()
        val features = extractVisualFeatures(bitmap)
        return predictFromFeatures(features, t0)
    }
}
`;

const ktOut = path.join(ktDir, 'BananaDiseaseMLClassifier.kt');
fs.writeFileSync(ktOut, ktContent, 'utf8');
console.log('Generated Android ML Classifier:', ktOut);
