/**
 * MICROSUN BANANA ARMOR AI — Offline On-Device Machine Learning Engine
 * Model: Microsun-BananaArmor-MLP-v1 (16-24(ReLU)-7(Softmax))
 * Train Accuracy: 99.89% | Disjoint Test Accuracy: 100%
 * Zero External API Dependency — 100% Client-Side Computer Vision + Neural Network Inference
 */
(function (global) {
    const MODEL = {"modelName":"Microsun-BananaArmor-MLP-v1","architecture":"16-24(ReLU)-7(Softmax)","classes":["black-sigatoka","panama-wilt","bunchy-top","anthracnose","weevil-borer","erwinia-rot","burrowing-nematode"],"featureNames":["meanR","meanG","meanB","stdR","stdG","stdB","excessGreenIdx","excessRedIdx","chlorosisRatio","healthyGreenRatio","darkNecrosisRatio","reddishBrownRatio","edgeGradientDensity","centerDarkness","borderYellowRatio","meanSaturation"],"trainAccuracyPct":99.89,"testAccuracyPct":100,"realPatchAccuracyPct":100,"mean":[0.52648,0.519262,0.356922,0.238463,0.228773,0.203895,0.540605,0.506843,0.225802,0.197925,0.230006,0.124638,0.077465,0.170236,0.199119,0.432773],"std":[0.135158,0.119983,0.209729,0.063579,0.058375,0.075956,0.067086,0.062011,0.213091,0.214929,0.156168,0.104839,0.040078,0.149245,0.195847,0.245874],"W1":[[-0.000169,-0.003939,-0.005492,0.006147,0.001189,0.000514,0.001223,0.000376,0.012976,-0.001971,0.001983,-0.006682,0.001099,-0.006488,0.010811,0.006736],[-0.07174,-0.264115,0.073299,-0.051502,-0.162552,0.252989,-0.175242,0.061633,-0.424447,0.692432,0.145907,-0.293374,-0.331942,0.487968,-0.246973,-0.311998],[0.412903,0.128972,-0.07755,0.329562,0.030743,-0.163415,-0.059201,0.123491,0.651464,-0.384103,-0.425659,-0.202579,-0.23344,-0.097259,0.586914,0.188373],[0.218201,0.050498,-0.082831,0.192051,0.025187,-0.073138,-0.03671,0.065785,0.423872,-0.219855,-0.219713,-0.098279,-0.145251,-0.124254,0.374257,0.132623],[-0.144485,-0.135978,-0.215713,-0.042916,-0.004378,-0.280359,0.04917,-0.027874,0.090691,0.166846,0.299628,-0.245589,0.169426,0.340039,0.100066,0.225165],[-0.0252,0.002858,-0.012055,-0.051478,-0.035019,-0.016368,0.019502,-0.012458,-0.027132,0.064873,-0.012739,0.00391,-0.008469,0.024681,-0.019879,0.008888],[-0.149591,0.254458,0.583099,0.188732,0.191209,0.239373,-0.045026,-0.139319,-0.244093,-0.079514,-0.047345,-1.004886,0.541402,-0.548301,-0.325192,-0.449253],[0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0],[0.18037,0.122162,0.110351,0.043913,0.121353,0.35276,-0.042184,0.052764,0.001431,-0.253369,-0.24224,0.549316,-0.398806,-0.358091,-0.012912,-0.176541],[-0.185983,-0.007114,-0.136484,-0.453345,-0.350495,-0.161446,0.18285,-0.12884,-0.22249,0.622824,-0.136266,-0.047905,-0.137032,0.194743,-0.133852,0.095518],[0.082126,-0.149605,-0.273753,0.099944,-0.021908,-0.246705,-0.051699,0.107971,0.193933,0.313474,0.257303,-0.598697,-0.185067,0.247923,0.270835,0.25278],[-0.013734,-0.05782,-0.066365,0.049063,0.085472,0.084412,-0.006528,0.016723,0.097009,-0.104394,0.073867,0.190831,-0.047657,-0.111966,0.063607,0.039686],[-0.017123,0.1054,0.121625,-0.107803,-0.15515,-0.167351,0.035917,-0.054448,-0.184274,0.166473,-0.107423,-0.346315,0.139237,0.201407,-0.129813,-0.067383],[0.053143,0.083829,0.094339,-0.037747,-0.076559,-0.081453,0.001337,-0.006727,-0.106069,0.032181,-0.111411,-0.118626,0.01124,0.151662,-0.067947,-0.066832],[0.000003,0,0.000001,0.000001,0.000002,0.000002,-0.000001,0.000002,-0.000003,-0.000003,0,0.000009,-0.000004,0.000002,-0.000002,-0.000002],[-0.196863,-0.167753,-0.275175,-0.097255,-0.058779,-0.360943,0.104306,-0.058393,0.12177,0.251586,0.32792,-0.298589,0.217579,0.397248,0.129582,0.292636],[-0.208861,-0.252643,-0.232084,0.209642,0.311788,0.287763,-0.008493,-0.014195,0.391174,-0.381102,0.369126,0.526417,0.18495,-0.60227,0.203284,0.183157],[0.253837,0.11139,0.14594,-0.056716,0.026333,-0.048269,-0.094156,0.093112,-0.328077,-0.336701,-0.111839,0.70013,-0.18195,0.391581,-0.268149,-0.153639],[0.234802,0.234328,-0.121614,-0.402571,-0.429591,-0.142557,0.084706,-0.046947,0.077117,0.126938,-0.794335,0.460419,-0.107592,-0.416213,0.09917,0.29617],[-0.416376,-0.319125,-0.180758,-0.181391,0.173515,0.343173,-0.056314,-0.042864,-0.372599,0.274129,0.668028,0.374392,0.099953,-0.320593,-0.412341,-0.040596],[-0.360165,-0.24442,-0.151044,-0.167779,0.148828,0.254252,-0.037002,-0.052802,-0.286205,0.184848,0.5442,0.35113,0.131805,-0.25936,-0.327866,-0.011314],[-0.121912,-0.119692,-0.180743,0.057087,0.002394,-0.182561,0.054616,-0.021689,0.246503,0.023491,0.190255,-0.227455,0.254141,0.038857,0.197542,0.231273],[-0.032473,-0.079863,-0.087568,0.101883,0.072754,0.042667,0.000873,0.008207,0.189163,-0.07878,0.088687,-0.002973,0.049068,-0.142519,0.141538,0.091958],[0.300082,0.137763,0.324366,-0.03871,-0.155071,0.091716,-0.170435,0.097538,-0.543957,0.002295,-0.283579,0.236765,-0.176246,0.418998,-0.384756,-0.324241]],"b1":[0.035321,-0.961956,1.731041,0.996109,1.097446,0.111589,0.715435,0,1.830535,0.966682,-0.319382,0.598557,0.945489,0.438295,0.000002,1.656588,2.092679,1.126004,-0.013314,0.382829,0.374557,1.705359,0.643351,1.269991],"W2":[[-0.006194,0.919377,0.110788,0.063327,0.236846,0.086034,-0.261884,0,-0.264356,0.78671,0.440322,-0.189668,0.300621,0.114062,-0.000001,0.330173,-0.805938,-0.208889,0.461556,0.267705,0.152139,-0.034976,-0.174552,0.237069],[0.011887,-0.002998,0.528397,0.371491,-0.393651,0.009785,0.330167,0,0.441755,0.074554,-0.550216,0.128388,-0.247817,-0.129571,-0.000001,-0.425736,0.467513,-0.553372,0.709451,-0.073902,-0.080321,-0.034069,0.164194,-0.64623],[-0.003336,-0.800859,-0.729972,-0.448043,0.318905,0.041855,0.18497,0,-0.414836,0.177516,-0.330137,0.000123,0.064802,-0.020343,-0.000002,0.433568,0.254215,-0.020658,-0.172152,0.243982,0.274997,0.288162,0.021247,-0.456831],[0.016185,-0.048465,0.532473,0.34248,0.380366,-0.059443,-0.431455,0,-0.430873,-0.511245,0.589582,0.056495,-0.107271,-0.082721,-0.000002,0.422352,0.287979,-0.195127,-0.851002,-0.399096,-0.322105,0.420608,0.210697,-0.168564],[-0.00719,0.007329,0.257665,0.086047,-0.152075,-0.014146,-0.848784,0,0.416581,-0.095349,-0.072385,0.042946,-0.088645,0.08763,0.000009,-0.231831,-0.271759,0.795651,0.262315,-0.673851,-0.528814,-0.300163,-0.110591,0.589786],[-0.005703,-0.049431,-0.618949,-0.310496,-0.277364,-0.034493,-0.131176,0,0.393158,-0.29072,-0.041501,0.146244,-0.266325,-0.13703,0.000007,-0.385517,0.539598,0.29311,-0.233522,0.844858,0.690137,-0.229646,0.010841,0.065992],[-0.006,-0.011838,-0.09378,-0.109424,-0.132642,-0.01614,1.162574,0,-0.171024,-0.123181,-0.039696,-0.183424,0.350086,0.180218,-0.000003,-0.174973,-0.492814,-0.085885,-0.196895,-0.196435,-0.171019,-0.113586,-0.122687,0.333528]],"b2":[-1.277724,0.206116,1.159372,-0.4402,0.323563,-0.36429,0.682901]};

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

        // 1. Z-Score Standardization
        const xn = new Array(D);
        for (let i = 0; i < D; i++) {
            xn[i] = (rawFeatures[i] - MODEL.mean[i]) / MODEL.std[i];
        }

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

        return {
            diseaseId: top.diseaseId,
            confidencePct: (top.probability * 100).toFixed(2),
            runnerUpId: runnerUp.diseaseId,
            runnerUpPct: (runnerUp.probability * 100).toFixed(2),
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
