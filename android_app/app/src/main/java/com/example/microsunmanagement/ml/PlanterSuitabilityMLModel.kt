package com.example.microsunmanagement.ml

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
    val modelName: String = "Microsun-PlanterAI-MultiTaskMLP-v1",
    val architecture: String = "12-24(ReLU)-[3 Softmax + 1 Score Regressor]"
)

/**
 * MICROSUN PLANTER AI — Offline Multi-Task MLP Neural Network (12-24(ReLU)-[3 Softmax + 1 Score Regressor])
 * Trained on 3,876 banana variety x Indian state x planting month samples
 * (99.09% test classification accuracy, Score R² = 0.9772).
 */
object PlanterSuitabilityMLModel {

    private val CLASSES = arrayOf("HIGHLY_SUITABLE", "CONDITIONAL_MODERATE", "HIGH_RISK")
    private val MEAN = doubleArrayOf(1440.394525, 39.002576, 14.098486, 3.198068, 0.318519, 6.510145, 0.32496, 0.359098, 0.155233, 1.092754, 0.140741, 0.141385)
    private val STD = doubleArrayOf(801.309394, 3.57746, 4.315722, 0.670806, 0.465902, 3.458422, 0.46836, 0.479736, 0.362127, 0.724827, 0.347754, 0.348418)
    private val W1: Array<DoubleArray> = arrayOf(
        doubleArrayOf(0.080304, -0.109344, 0.643656, -0.098635, -0.536055, -0.542892, -0.446453, -0.098137, -0.624758, -0.401799, -0.052196, 0.160164),
        doubleArrayOf(0.272787, 0.423343, -0.669743, -0.100315, -0.300698, 0.114754, -0.595141, 0.221922, -0.237377, 0.153881, -0.094921, 0.318398),
        doubleArrayOf(0.084051, 0.114901, 1.025225, 0.440844, -0.325967, 0.014075, -0.733726, 0.610922, -0.027708, -1.367727, -0.14782, 0.170225),
        doubleArrayOf(-0.590433, -0.443325, -0.101086, -0.270286, 0.134397, -0.021886, 0.097322, 0.303068, 0.748757, 0.399779, -0.017466, -0.045328),
        doubleArrayOf(-0.359324, -0.276045, 0.217057, -0.10941, 0.104475, -0.016446, 0.558931, 0.409606, 1.025281, 0.605828, -0.188458, 0.017346),
        doubleArrayOf(1.186525, 1.681333, -1.944801, -0.266316, -0.265074, -0.258925, -0.545183, 0.104062, 0.09751, 0.947705, 0.05215, 0.069974),
        doubleArrayOf(0.799804, -0.415151, -1.881547, 0.049511, 0.785244, 0.091204, -0.510092, -1.320804, -0.269388, 0.120045, 0.021741, 0.145323),
        doubleArrayOf(-0.818796, -0.171579, 0.55866, 0.22929, -0.468811, 0.381565, -0.290163, -0.348904, -0.913483, -0.786735, -0.455438, 0.301513),
        doubleArrayOf(0.027848, 0.048183, 0.183401, -0.148812, 0.152298, -0.038989, 0.046225, 0.212329, 0.179963, 0.180038, -0.198309, 0.071222),
        doubleArrayOf(-0.252571, -0.220155, -0.055217, -0.09653, 0.407935, 0.016858, 0.619609, 0.153789, 0.332694, -0.050424, -0.067685, -0.177545),
        doubleArrayOf(0.202004, 0.202741, 0.698809, 0.560319, -0.523438, -0.065737, 0.80737, -0.860768, 0.080615, -0.052631, 0.205301, 0.421964),
        doubleArrayOf(0.271385, 0.047868, -1.048041, 0.220244, 0.375308, -0.249984, 0.006034, -0.453494, -0.306378, -0.355631, 0.165959, 0.236626),
        doubleArrayOf(-0.207563, 0.174269, 0.344818, 0.331834, -0.186737, 0.329355, 0.639305, -0.419968, -0.168656, -0.233733, -0.242415, 0.257092),
        doubleArrayOf(0.058686, -0.17025, 0.445107, -0.596343, 0.259246, -0.161122, 0.699827, 0.740046, 0.402391, 1.085894, -0.629127, 0.091559),
        doubleArrayOf(0.277309, 0.597914, -1.042636, 0.051874, 0.366486, 0.445477, -0.129086, -0.525544, -0.004475, 0.137891, 0.182237, 0.297843),
        doubleArrayOf(0.105789, 0.098515, -0.163725, 0.60874, -0.041273, -0.314482, -0.701482, -0.219026, -0.280935, 0.003839, -0.202574, 0.164972),
        doubleArrayOf(-0.136117, 0.418507, -0.638158, 0.120437, 0.22313, 0.016001, 0.122077, -0.012872, -0.102282, -0.042566, 0.199142, -0.019555),
        doubleArrayOf(0.144505, 0.217919, 0.424849, 0.282905, -0.290995, -0.03306, 0.184325, -0.848719, 0.624795, -0.538696, 0.021781, 0.49927),
        doubleArrayOf(0.015531, 0.052852, 0.352121, 0.134312, -0.125821, 0.09088, 0.214861, -0.258845, -0.391003, -0.559758, 0.067165, -0.103952),
        doubleArrayOf(0.430366, 0.49, -0.245257, -0.120122, 0.108135, -0.269425, -0.303168, -0.937346, -0.446395, 0.752409, 0.14571, 0.578198),
        doubleArrayOf(0.32239, 0.532541, -0.375922, -0.799996, 0.274572, 0.247938, -0.809245, 0.371058, -0.042625, 0.289943, 0.34335, -0.296886),
        doubleArrayOf(-0.577797, -0.558146, -0.115655, 0.476672, -0.259487, 0.116024, 0.139383, 0.140006, 0.733596, 0.551228, 0.464428, -0.172336),
        doubleArrayOf(-0.255837, -0.272493, 0.972383, -0.163624, 0.691426, 0.077331, -0.581018, -0.721358, 0.417322, 0.375807, 0.469124, 0.427274),
        doubleArrayOf(-0.312821, -0.466065, -0.052611, -0.306632, -0.013666, -0.079083, 0.070714, 1.130313, 0.92576, 0.838431, -0.019247, -0.145949)
    )
    private val B1 = doubleArrayOf(0.833788, 1.000923, -1.057397, -0.238509, -0.139864, 0.134219, 0.810575, 0.839005, -0.204279, 0.130357, -0.563051, 0.43705, -0.254307, -0.711019, 0.576369, 0.017837, -0.249593, 0.207539, 0.134271, 1.226504, 0.038681, -0.011296, -0.258171, -0.265904)
    private val W_CLS: Array<DoubleArray> = arrayOf(
        doubleArrayOf(-1.06273, -0.860622, 0.387389, 0.633171, 0.84634, -2.403072, -0.023138, -1.396738, 0.223053, 0.373263, -0.392009, 0.275392, -0.360086, 1.014139, -0.991668, -0.057771, -0.293148, 0.265976, -0.391889, -1.213133, -0.979013, 0.967081, 0.490124, 0.947055),
        doubleArrayOf(0.292539, 0.457613, -1.393941, -0.037548, 0.096701, 1.32931, -1.701346, 0.574684, -0.013517, -0.256462, 1.285942, -0.810619, 0.728192, 0.267392, 0.095363, -0.50607, 0.080041, 0.516895, 0.118692, 0.411499, 0.85469, -0.190431, -1.304757, 0.06599),
        doubleArrayOf(0.62772, 0.441057, 0.918645, -0.581107, -1.05833, 1.042408, 1.736229, 0.854329, -0.184569, -0.140327, -0.911509, 0.547019, -0.348572, -1.333801, 0.904459, 0.59075, 0.242429, -0.778965, 0.288868, 0.785784, -0.053314, -0.75528, 0.825543, -1.03808)
    )
    private val B_CLS = doubleArrayOf(-0.891294, 0.316047, 0.420037)
    private val W_REG = doubleArrayOf(-0.226723, -0.103799, -0.151814, -0.628743, -0.218472, -0.201802, -0.407052, -0.183315, 0.200455, 0.575959, -0.164555, -0.192819, -0.050822, 0.101356, -0.030926, -0.025269, -0.632622, 0.86043, -0.453664, -0.063696, -0.000391, 0.207064, -0.238145, 0.576234)
    private val B_REG = 0.047178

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
