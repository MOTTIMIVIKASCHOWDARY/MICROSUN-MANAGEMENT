/**
 * MICROSUN BANANA ARMOR AI — Offline On-Device Machine Learning Engine
 * Model: Microsun-BananaArmor-MLP-v2 (16-24(ReLU)-8(Softmax))
 * Train Accuracy: 99.71% | Disjoint Test Accuracy: 100%
 * Zero External API Dependency — 100% Client-Side Computer Vision + Neural Network Inference
 */
(function (global) {
    const MODEL = {"modelName":"Microsun-BananaArmor-MLP-v2","architecture":"16-24(ReLU)-8(Softmax)","classes":["black-sigatoka","panama-wilt","bunchy-top","anthracnose","weevil-borer","erwinia-rot","burrowing-nematode","healthy-banana"],"featureNames":["meanR","meanG","meanB","stdR","stdG","stdB","excessGreenIdx","excessRedIdx","chlorosisRatio","healthyGreenRatio","darkNecrosisRatio","reddishBrownRatio","edgeGradientDensity","centerDarkness","borderYellowRatio","meanSaturation"],"trainAccuracyPct":99.71,"testAccuracyPct":100,"realPatchAccuracyPct":100,"mean":[0.482506,0.478709,0.32787,0.240018,0.235141,0.203158,0.537586,0.498356,0.201075,0.204346,0.285163,0.114411,0.075789,0.207618,0.177178,0.40167],"std":[0.172799,0.156572,0.210893,0.059587,0.058436,0.072253,0.064466,0.0618,0.210045,0.205336,0.207448,0.102423,0.038098,0.178786,0.19312,0.247215],"W1":[[-0.312871,0.110892,0.435341,0.209774,0.180989,0.106735,-0.075243,-0.135294,-0.231259,-0.260205,0.123824,-0.900591,0.432158,-0.469911,-0.299927,-0.52097],[0.145117,0.144922,0.250521,-0.118799,-0.01904,-0.033137,-0.066338,-0.007148,-0.39092,-0.1582,-0.112369,0.175933,0.069197,0.349869,-0.317707,-0.19872],[-0.066666,0.173991,0.295171,0.07835,0.033837,0.029283,-0.023983,-0.083845,-0.103764,-0.059385,-0.068776,-0.516381,0.296178,-0.207597,-0.142545,-0.203734],[-0.164746,-0.253275,-0.014779,0.139474,0.060469,0.205714,-0.127035,-0.008374,-0.369464,0.326462,0.206474,-0.360866,-0.374321,0.48167,-0.187552,-0.451825],[0.061761,0.026354,0.006517,0.004693,0.001338,-0.00927,-0.009735,0.005361,0.006808,-0.035886,-0.038461,0.046904,-0.035029,0.060293,0.012348,0.003546],[-0.017154,-0.046875,-0.048108,0.065346,0.043284,0.0354,-0.004793,0.004911,0.094888,-0.045221,0.037141,0.043509,0.015332,-0.067706,0.066935,0.036795],[-0.097848,-0.114897,-0.131056,-0.042216,-0.011797,-0.138958,0.028396,-0.03119,0.008781,0.105859,0.178885,-0.162371,0.08708,0.201456,0.034411,0.087923],[-0.610662,-0.435369,-0.213355,-0.151608,0.197252,0.172357,0.08898,-0.086424,-0.305626,0.070372,0.566192,0.302859,0.177881,-0.227609,-0.330006,-0.161093],[0.288209,0.256117,0.235709,0.039329,0.060815,0.280131,-0.043869,0.037617,-0.051176,-0.298267,-0.389012,0.478589,-0.301974,-0.249284,-0.075292,-0.211611],[-0.161338,-0.110227,-0.05713,-0.042539,0.053909,0.030763,0.016129,-0.031074,-0.073586,0.006333,0.140976,0.075451,0.054419,-0.031486,-0.080697,-0.042825],[-0.053368,0.174661,-0.082548,-0.629481,-0.533736,-0.056335,0.14243,-0.135596,-0.135894,0.865364,-0.390915,0.343594,-0.070713,0.116137,-0.055513,0.355801],[0.327696,0.16843,0.246655,-0.117856,-0.047984,0.08275,-0.074235,0.060465,-0.499721,-0.167737,-0.187703,0.523949,-0.141763,0.420175,-0.398772,-0.201965],[-0.024861,0.067121,-0.035778,-0.274929,-0.189478,0.001347,0.064107,-0.057058,-0.071057,0.31423,-0.161034,0.272772,-0.012202,0.035541,-0.047387,0.145992],[-0.111432,-0.127852,-0.152675,-0.053729,-0.020824,-0.162821,0.035003,-0.036072,0.009923,0.136319,0.20435,-0.195358,0.096697,0.236624,0.041858,0.108202],[-0.4158,-0.325428,0.112987,0.027819,0.080666,0.196169,-0.108228,0.022832,-0.692935,0.165795,0.381204,-0.245835,-0.182357,-0.067336,-0.533557,-0.6425],[-0.216781,-0.376363,-0.391914,0.055146,0.085528,-0.385435,0.053214,0.041705,0.057602,0.140024,0.593166,-0.562438,0.101359,0.54817,0.157817,0.180955],[-0.085157,-0.025599,-0.054626,-0.073397,-0.094108,-0.205573,0.040486,-0.039096,0.008216,0.158473,0.098141,-0.33294,0.202321,0.165186,0.024193,0.112656],[-0.014379,0.096014,0.108455,-0.101983,-0.100692,-0.146441,0.015959,-0.043177,-0.128404,0.084816,-0.044546,-0.289106,0.161147,0.127636,-0.097354,-0.029176],[0.724912,0.303401,-0.069088,0.505939,-0.032293,-0.165806,-0.142582,0.166406,0.842395,-0.469252,-0.568776,-0.254349,-0.314847,-0.058077,0.732801,0.264421],[-0.390772,-0.374384,-0.290585,0.172288,0.389024,0.40933,0.068129,-0.035338,0.345861,-0.35529,0.351774,0.815052,0.133748,-0.765409,0.126598,0.07195],[0.100437,0.131216,-0.019313,-0.148535,-0.127291,-0.05799,0.047698,-0.002525,0.042676,0.048646,-0.2867,0.207127,-0.041607,-0.145333,0.027235,0.107721],[0.028557,0.033574,-0.027936,-0.120039,-0.187178,-0.070712,0.026284,0.007181,-0.075389,0.373988,-0.054624,-0.166734,-0.199556,0.137336,0.010871,0.054083],[0.023538,0.028209,-0.020774,-0.093473,-0.14403,-0.056775,0.020691,0.006347,-0.058025,0.29334,-0.044147,-0.129632,-0.157133,0.107983,0.009082,0.041424],[-0.101237,-0.072568,-0.146909,0.028915,-0.095827,-0.243664,0.055651,-0.00037,0.24985,0.19761,0.14373,-0.496496,0.29702,0.063909,0.221868,0.263733]],"b1":[0.721461,1.469631,0.280107,-0.032694,-0.070145,0.404529,0.780312,1.038354,1.548195,0.3021,0.936763,1.263221,0.4999,0.951136,0.181435,1.221467,1.312502,0.756164,1.694761,2.388305,-0.211042,-0.301829,-0.248555,2.223832],"W2":[[-0.332569,-0.001559,-0.141537,0.507077,-0.001181,-0.108956,0.11808,-0.107781,-0.208988,-0.041695,0.902164,0.037616,0.291281,0.159507,0.306299,0.217821,0.184693,0.162671,0.042585,-0.935911,0.132008,0.464968,0.360178,0.152087],[0.386838,-0.460324,0.153104,0.026055,-0.011,0.097763,-0.219336,-0.085903,0.346003,-0.02276,0.472795,-0.694595,0.210802,-0.258162,-0.06512,-0.789418,-0.190097,-0.195195,0.773331,0.543135,0.273578,-0.05524,-0.043943,-0.035223],[0.013717,0.010318,0.073986,-0.710875,-0.005453,0.033978,0.150053,0.336544,-0.391361,0.107483,0.234129,-0.216566,0.159972,0.176285,-0.756678,0.144541,0.191393,0.075721,-0.928604,0.394662,-0.067375,-0.204401,-0.155933,0.270895],[-0.463435,-0.367416,-0.177043,-0.19994,-0.006071,0.080308,0.174863,-0.490955,-0.509793,-0.138733,-0.742179,-0.205424,-0.357973,0.203184,-0.228014,0.639736,0.186307,-0.034576,0.703827,0.004846,-0.320699,-0.087671,-0.067351,0.486836],[-0.78779,0.405911,-0.373408,0.156333,0.093149,-0.018129,-0.077066,-0.552173,0.540926,-0.105767,-0.093502,0.741361,0.017659,-0.095933,-0.583998,-0.08999,-0.238615,-0.114033,0.487501,-0.234947,0.124172,-0.010081,-0.00704,-0.446967],[-0.092176,0.032918,-0.134188,-0.243365,-0.044022,0.027467,-0.192592,0.610486,0.288879,0.124589,-0.102413,0.2649,0.042073,-0.23121,0.412923,-0.416647,-0.279513,-0.214997,-0.857958,0.82264,-0.071039,-0.011993,-0.006544,-0.410093],[0.943601,0.355675,0.593496,-0.117552,-0.022042,-0.096038,-0.098788,-0.276787,0.098339,-0.083219,-0.205529,0.165689,-0.150688,-0.114539,0.189175,-0.204631,0.082514,0.298711,-0.107885,-0.683394,-0.066915,-0.011499,-0.007831,-0.005215],[0.330503,0.018201,0.021875,0.547154,-0.001035,-0.008902,0.145176,0.542235,-0.177957,0.149235,-0.477333,-0.093662,-0.206414,0.162702,0.700061,0.488742,0.065971,0.027398,-0.119926,0.062114,-0.001143,-0.075218,-0.059418,-0.012888]],"b2":[-1.02467,-0.18997,1.919019,0.113684,0.391257,-0.030354,0.251414,-2.528989]};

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
