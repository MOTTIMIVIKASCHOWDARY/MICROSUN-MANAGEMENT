/**
 * Generates ml_training/Microsun_Banana_Disease_ML_Colab.ipynb cleanly as valid Jupyter v4 JSON.
 */
const fs = require('fs');
const path = require('path');

function md(lines) {
    return {
        cell_type: 'markdown',
        metadata: {},
        source: lines.map((l, i) => (i < lines.length - 1 ? l + '\n' : l))
    };
}

function code(lines) {
    return {
        cell_type: 'code',
        execution_count: null,
        metadata: {},
        outputs: [],
        source: lines.map((l, i) => (i < lines.length - 1 ? l + '\n' : l))
    };
}

const nb = {
    nbformat: 4,
    nbformat_minor: 5,
    metadata: {
        colab: {
            provenance: [],
            toc_visible: true
        },
        kernelspec: {
            display_name: 'Python 3',
            name: 'python3'
        },
        language_info: {
            name: 'python'
        }
    },
    cells: [
        md([
            '# 🍌 MICROSUN — Banana Disease Classification Using On-Device Machine Learning',
            '',
            '**100% Offline, Zero-Paid-API ML Pipeline** powering **BANANA ARMOR AI** on Web (`banana_ml_engine.js`) and Android (`BananaDiseaseMLClassifier.kt`).',
            '',
            '### What This Notebook Demonstrates:',
            '1. **Dataset Loading & Inspection:** Loads `banana_disease_raw_features.csv` (65 unaugmented image patches from 13 plant pathology & healthy canopy images) and `banana_disease_dataset.csv` (1,280 supervised rows across **8 classes** with explicit `is_augmented` and disjoint `train`/`test` split flags).',
            '2. **16-Feature Computer Vision Extractor (Python):** Extracts RGB/HSV statistics, Excess Green (`ExG`), Excess Red (`ExR`), Chlorosis yellowing %, Healthy Green %, Dark Necrosis %, Reddish-Brown lesion %, Sobel/finite-difference Edge Density, and Center-vs-Border spatial lesion ratios.',
            '3. **Multi-Algorithm ML Comparison:** Trains & evaluates **MLP Neural Network (`16→24→8`)**, **Random Forest**, **SVM (RBF Kernel)**, and **K-Nearest Neighbors (KNN)** with Confusion Matrix, Classification Report, and Loss Curve.',
            '4. **Live Prediction & Out-of-Distribution (OOD) Guard:** Tests real sample leaf images directly in Colab (plus lets you upload any leaf photo) and flags atypical/unfamiliar symptoms when confidence is low or Z-distance is high.',
            '5. **Optional BananaLSD Benchmark (1,600 Field Images):** Shows how to download the open-source BananaLSD dataset (`kagglehub`) for extended transfer-learning CNN training.'
        ]),
        code([
            '# Step 1: Import ML & Computer Vision Libraries',
            'import io, math, time, requests',
            'import numpy as np',
            'import pandas as pd',
            'import matplotlib.pyplot as plt',
            'import seaborn as sns',
            'from PIL import Image',
            '',
            'from sklearn.preprocessing import StandardScaler, LabelEncoder',
            'from sklearn.neural_network import MLPClassifier',
            'from sklearn.ensemble import RandomForestClassifier',
            'from sklearn.svm import SVC',
            'from sklearn.neighbors import KNeighborsClassifier',
            'from sklearn.metrics import accuracy_score, classification_report, confusion_matrix',
            '',
            'plt.rcParams["figure.dpi"] = 110',
            'print("✅ Libraries loaded successfully!")'
        ]),
        md([
            '## 1. Load & Inspect the Dataset (`GitHub Repo -> Colab`)',
            'This pulls the exact CSV dataset files stored in `ml_training/` of `MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT`.'
        ]),
        code([
            'BASE_RAW_URL = "https://raw.githubusercontent.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT/main/ml_training"',
            '',
            'raw_df = pd.read_csv(f"{BASE_RAW_URL}/banana_disease_raw_features.csv")',
            'df = pd.read_csv(f"{BASE_RAW_URL}/banana_disease_dataset.csv")',
            '',
            'print(f"Raw Image-Patch Dataset Shape : {raw_df.shape}")',
            'print(f"Full Supervised Dataset Shape : {df.shape}")',
            'print("\\nClass Breakdown (Full Dataset):")',
            'print(df.groupby(["label", "split", "is_augmented"]).size().unstack(fill_value=0))',
            'display(raw_df.head(10))'
        ]),
        code([
            '# Visualize Class Distribution & Feature Correlation Heatmap',
            'FEATURE_COLS = [',
            '    "meanR", "meanG", "meanB", "stdR", "stdG", "stdB",',
            '    "excessGreenIdx", "excessRedIdx", "chlorosisRatio", "healthyGreenRatio",',
            '    "darkNecrosisRatio", "reddishBrownRatio", "edgeGradientDensity",',
            '    "centerDarkness", "borderYellowRatio", "meanSaturation"',
            ']',
            '',
            'fig, axes = plt.subplots(1, 2, figsize=(15, 5))',
            'sns.countplot(data=df, y="label", hue="split", ax=axes[0], palette="viridis")',
            'axes[0].set_title("Dataset Samples per Class & Disjoint Train/Test Split")',
            '',
            'corr = raw_df[FEATURE_COLS].corr()',
            'sns.heatmap(corr, cmap="RdYlGn", center=0, ax=axes[1], xticklabels=True, yticklabels=True)',
            'axes[1].set_title("16 Computer-Vision Feature Correlation Matrix (Raw Patches)")',
            'plt.tight_layout()',
            'plt.show()'
        ]),
        md([
            '## 2. Train & Compare 4 Supervised ML Algorithms',
            'We fit `StandardScaler` **strictly on the `train` split** (zero data leakage) and evaluate on the **disjoint `test` split** plus the **unseen original crop patches**.'
        ]),
        code([
            'train_df = df[df["split"] == "train"].copy()',
            'test_df = df[df["split"] == "test"].copy()',
            'unseen_orig_df = test_df[test_df["is_augmented"] == False].copy()',
            '',
            'le = LabelEncoder()',
            'y_train = le.fit_transform(train_df["label"])',
            'y_test = le.transform(test_df["label"])',
            'y_unseen_orig = le.transform(unseen_orig_df["label"])',
            '',
            'scaler = StandardScaler()',
            'X_train = scaler.fit_transform(train_df[FEATURE_COLS].values)',
            'X_test = scaler.transform(test_df[FEATURE_COLS].values)',
            'X_unseen_orig = scaler.transform(unseen_orig_df[FEATURE_COLS].values)',
            '',
            'models = {',
            '    "MLP Neural Net (16-24-8, Deployed)": MLPClassifier(',
            '        hidden_layer_sizes=(24,), activation="relu", solver="adam",',
            '        alpha=0.005, learning_rate_init=0.006, max_iter=350, random_state=42',
            '    ),',
            '    "Random Forest (100 Trees)": RandomForestClassifier(n_estimators=100, random_state=42),',
            '    "SVM (RBF Kernel)": SVC(kernel="rbf", C=3.0, probability=True, random_state=42),',
            '    "KNN (k=5)": KNeighborsClassifier(n_neighbors=5)',
            '}',
            '',
            'results = []',
            'trained_models = {}',
            'for name, clf in models.items():',
            '    t0 = time.time()',
            '    clf.fit(X_train, y_train)',
            '    train_time = (time.time() - t0) * 1000',
            '    tr_acc = accuracy_score(y_train, clf.predict(X_train)) * 100',
            '    te_acc = accuracy_score(y_test, clf.predict(X_test)) * 100',
            '    orig_acc = accuracy_score(y_unseen_orig, clf.predict(X_unseen_orig)) * 100',
            '    results.append({',
            '        "Algorithm": name,',
            '        "Train Acc (%)": round(tr_acc, 2),',
            '        "Disjoint Test Acc (%)": round(te_acc, 2),',
            '        "Unseen Original Crop Acc (%)": round(orig_acc, 2),',
            '        "Fit Time (ms)": round(train_time, 1)',
            '    })',
            '    trained_models[name] = clf',
            '',
            'res_df = pd.DataFrame(results)',
            'display(res_df)'
        ]),
        code([
            '# Detailed Evaluation of the Deployed MLP Neural Network Architecture (16 -> 24 ReLU -> 8 Softmax)',
            'mlp = trained_models["MLP Neural Net (16-24-8, Deployed)"]',
            'y_pred = mlp.predict(X_test)',
            '',
            'print("Classification Report (Disjoint Test Set, n=" + str(len(y_test)) + "):\\n")',
            'print(classification_report(y_test, y_pred, target_names=le.classes_))',
            '',
            'fig, axes = plt.subplots(1, 2, figsize=(14, 5))',
            'cm = confusion_matrix(y_test, y_pred)',
            'sns.heatmap(cm, annot=True, fmt="d", cmap="Greens",',
            '            xticklabels=le.classes_, yticklabels=le.classes_, ax=axes[0])',
            'axes[0].set_title("MLP Neural Network Confusion Matrix (Test Split)")',
            'axes[0].set_xlabel("Predicted Class")',
            'axes[0].set_ylabel("True Class")',
            '',
            'axes[1].plot(mlp.loss_curve_, color="#1b5e20", linewidth=2)',
            'axes[1].set_title("MLP Training Cross-Entropy Loss Curve")',
            'axes[1].set_xlabel("Epoch")',
            'axes[1].set_ylabel("Loss")',
            'axes[1].grid(True, alpha=0.3)',
            'plt.tight_layout()',
            'plt.show()'
        ]),
        md([
            '## 3. Live Computer-Vision Feature Extraction + Prediction on Real Repo Images',
            'Exact Python version of our Web (`banana_ml_engine.js`) and Android (`BananaDiseaseMLClassifier.kt`) feature extractor, including **Out-of-Distribution (OOD) RMS Z-score distance check**.'
        ]),
        code([
            'def extract_16_features_from_pil(pil_img):',
            '    img = pil_img.convert("RGB").resize((128, 128), Image.BILINEAR)',
            '    arr = np.asarray(img, dtype=np.float64) / 255.0',
            '    r, g, b = arr[:, :, 0], arr[:, :, 1], arr[:, :, 2]',
            '',
            '    max_c = np.maximum(np.maximum(r, g), b)',
            '    min_c = np.minimum(np.minimum(r, g), b)',
            '    delta = max_c - min_c',
            '    val = max_c',
            '    sat = np.where(max_c > 1e-4, delta / np.maximum(max_c, 1e-4), 0.0)',
            '',
            '    hue = np.zeros_like(max_c)',
            '    mask = delta > 1e-4',
            '    rm = mask & (max_c == r)',
            '    gm = mask & (max_c == g) & (~rm)',
            '    bm = mask & (~rm) & (~gm)',
            '    hue[rm] = 60.0 * (((g[rm] - b[rm]) / delta[rm]) % 6.0)',
            '    hue[gm] = 60.0 * (((b[gm] - r[gm]) / delta[gm]) + 2.0)',
            '    hue[bm] = 60.0 * (((r[bm] - g[bm]) / delta[bm]) + 4.0)',
            '    hue = np.where(hue < 0.0, hue + 360.0, hue)',
            '',
            '    is_yellow = (hue >= 35.0) & (hue <= 72.0) & (sat > 0.22) & (val > 0.32)',
            '    is_green  = (hue > 72.0) & (hue <= 165.0) & (sat > 0.18) & (val > 0.18)',
            '    is_dark   = (val < 0.32)',
            '    is_redbr  = (((hue >= 0.0) & (hue < 35.0)) | (hue >= 330.0)) & (sat > 0.20) & (val >= 0.18) & (val < 0.78)',
            '',
            '    center_mask = np.zeros((128, 128), dtype=bool)',
            '    center_mask[32:96, 32:96] = True',
            '    center_dark = np.mean(is_dark[center_mask])',
            '    border_yellow = np.mean(is_yellow[~center_mask])',
            '',
            '    luma = 0.299 * r + 0.587 * g + 0.114 * b',
            '    gx = np.abs(luma[1:-1, 2:] - luma[1:-1, :-2])',
            '    gy = np.abs(luma[2:, 1:-1] - luma[:-2, 1:-1])',
            '    edge_density = float(np.mean(0.5 * (gx + gy)))',
            '',
            '    mr, mg, mb = float(np.mean(r)), float(np.mean(g)), float(np.mean(b))',
            '    exG = (2.0 * mg - mr - mb + 2.0) / 4.0',
            '    exR = (1.4 * mr - mg + 1.0) / 2.4',
            '',
            '    return np.array([',
            '        mr, mg, mb, float(np.std(r)), float(np.std(g)), float(np.std(b)),',
            '        exG, exR, float(np.mean(is_yellow)), float(np.mean(is_green)),',
            '        float(np.mean(is_dark)), float(np.mean(is_redbr)),',
            '        edge_density, float(center_dark), float(border_yellow), float(np.mean(sat))',
            '    ])',
            '',
            'def predict_pil_image(pil_img, title="Sample"):',
            '    feats = extract_16_features_from_pil(pil_img)',
            '    xn = scaler.transform(feats.reshape(1, -1))',
            '    rms_z = float(np.sqrt(np.mean(xn ** 2)))',
            '    probs = mlp.predict_proba(xn)[0]',
            '    top_idx = int(np.argmax(probs))',
            '    pred_label = le.inverse_transform([top_idx])[0]',
            '    conf = probs[top_idx] * 100.0',
            '    is_ood = (probs[top_idx] < 0.55) or (rms_z > 5.0)',
            '    status = "⚠️ LOW CONFIDENCE / OOD" if is_ood else "✅ VERIFIED MATCH"',
            '    print(f"{title:26s} -> Pred: {pred_label:18s} | Conf: {conf:6.2f}% | Z-dist: {rms_z:.2f} | {status}")',
            '',
            '# Test live on real images from GitHub repo!',
            'WEB_IMG_BASE = "https://raw.githubusercontent.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT/main/web_app"',
            'samples = [',
            '    ("black_sigatoka.jpg", f"{WEB_IMG_BASE}/disease_images/black_sigatoka.jpg"),',
            '    ("panama_wilt.jpg", f"{WEB_IMG_BASE}/disease_images/panama_wilt.jpg"),',
            '    ("banana_weevil_borer.jpg", f"{WEB_IMG_BASE}/disease_images/banana_weevil_borer.jpg"),',
            '    ("erwinia_corm_rot.jpg", f"{WEB_IMG_BASE}/disease_images/erwinia_corm_rot.jpg"),',
            '    ("burrowing_nematode.jpg", f"{WEB_IMG_BASE}/disease_images/burrowing_nematode.jpg"),',
            '    ("healthy_banana.png", f"{WEB_IMG_BASE}/disease_images/healthy_banana.png")',
            ']',
            'for fname, url in samples:',
            '    resp = requests.get(url, timeout=15)',
            '    if resp.status_code == 200:',
            '        predict_pil_image(Image.open(io.BytesIO(resp.content)), fname)',
            '    else:',
            '        print(f"Could not fetch {fname}: HTTP {resp.status_code}")'
        ]),
        md([
            '## 4. Upload Your Own Banana Leaf Image in Google Colab (Interactive Test)',
            'Run this cell in Colab to upload any photo from your computer/phone and see the live ML prediction & top-3 class probabilities.'
        ]),
        code([
            'try:',
            '    from google.colab import files',
            '    uploaded = files.upload()',
            '    for fn, raw_bytes in uploaded.items():',
            '        pil_im = Image.open(io.BytesIO(raw_bytes))',
            '        plt.figure(figsize=(3.5, 3.5))',
            '        plt.imshow(pil_im)',
            '        plt.axis("off")',
            '        plt.title(fn)',
            '        plt.show()',
            '        predict_pil_image(pil_im, fn)',
            'except ImportError:',
            '    print("Run this cell inside Google Colab to upload local leaf images interactively.")'
        ]),
        md([
            '## 5. (Optional Benchmark) Open-Source BananaLSD 1,600-Image Dataset + MobileNetV2 CNN',
            'To scale beyond the 8 core classes to additional foliar diseases (**Cordana**, **Pestalotiopsis**, **Sigatoka**, **Healthy** across 1,600 real field images), uncomment and run this cell using `kagglehub`.'
        ]),
        code([
            '# Uncomment to run open-source BananaLSD (1,600 field images) CNN training in Google Colab GPU:',
            '# !pip install -q kagglehub tensorflow',
            '# import kagglehub, tensorflow as tf',
            '# dataset_path = kagglehub.dataset_download("shifatearman/bananalsd")',
            '# print("Downloaded BananaLSD dataset to:", dataset_path)',
            '# train_ds = tf.keras.utils.image_dataset_from_directory(dataset_path, validation_split=0.2, subset="training", seed=42, image_size=(224, 224), batch_size=32)',
            '# val_ds   = tf.keras.utils.image_dataset_from_directory(dataset_path, validation_split=0.2, subset="validation", seed=42, image_size=(224, 224), batch_size=32)',
            '# base_model = tf.keras.applications.MobileNetV2(input_shape=(224, 224, 3), include_top=False, weights="imagenet")',
            '# base_model.trainable = False',
            '# cnn = tf.keras.Sequential([tf.keras.layers.Rescaling(1./127.5, offset=-1), base_model, tf.keras.layers.GlobalAveragePooling2D(), tf.keras.layers.Dense(len(train_ds.class_names), activation="softmax")])',
            '# cnn.compile(optimizer="adam", loss="sparse_categorical_crossentropy", metrics=["accuracy"])',
            '# cnn.fit(train_ds, validation_data=val_ds, epochs=5)'
        ])
    ]
};

const outPath = path.join(__dirname, 'Microsun_Banana_Disease_ML_Colab.ipynb');
fs.writeFileSync(outPath, JSON.stringify(nb, null, 2), 'utf8');
console.log('Generated Google Colab Notebook:', outPath);
