# 🌿 MICROSUN MANAGEMENT - Smart Banana Crop Agricultural AI System

> **All-in-One Precision Agriculture Web Platform, Native Android Jetpack Compose App & DevSecOps CI/CD Automation Pipeline**

[![Live Application](https://img.shields.io/badge/Live%20App-GitHub%20Pages-brightgreen?style=for-the-badge&logo=github)](https://mottimivikaschowdary.github.io/MICROSUN-MANAGEMENT/)
[![GitHub Repository](https://img.shields.io/badge/GitHub-Repository-blue?style=for-the-badge&logo=github)](https://github.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT)
[![CI/CD Pipeline Status](https://img.shields.io/badge/CI%2FCD-100%25%20PASSED%20%E2%9C%85-success?style=for-the-badge&logo=githubactions)](https://github.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT/actions)
[![Android Build Status](https://img.shields.io/badge/Android%20App-Native%20Compose%20|%20API%2036-green?style=for-the-badge&logo=android)](android_app/)

---

## 🌐 Quick Access & Deployment Links

- 🚀 **Live Web Application**: **[https://mottimivikaschowdary.github.io/MICROSUN-MANAGEMENT/](https://mottimivikaschowdary.github.io/MICROSUN-MANAGEMENT/)**
- 🐙 **GitHub Source Repository**: **[https://github.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT](https://github.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT)**
- ⚙️ **GitHub Actions CI/CD Dashboard**: **[https://github.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT/actions](https://github.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT/actions)**

---

## 📋 Overview & Problem Solved

**MICROSUN MANAGEMENT** is a full-stack precision agriculture platform designed for banana farmers, agricultural workers, bulk traders, hotels, and supermarket buyers.

Banana growers frequently deal with sudden crop diseases, unpredictable weather risks, high machinery rental costs, language barriers, and APMC middleman broker fees. MICROSUN solves these challenges by unifying **voice-controlled navigation**, **AI camera leaf disease diagnosis**, **precision NPK/spray dosage calculators**, **district climate risk alerts**, **equipment & crew rentals**, **ROI analytics**, **live mandi prices**, and **direct farmgate escrow trading** in **12 Indian languages** with real-time cloud sync between Web and Android.

---

## 📱 Native Android App (Kotlin + Jetpack Compose)

- **Source Code Path**: [`android_app/`](android_app/)
- **Application ID**: `com.example.microsunmanagement`
- **Main Activity**: [`MainActivity.kt`](android_app/app/src/main/java/com/example/microsunmanagement/MainActivity.kt)
- **Target & Compile SDK**: Android SDK **36** (`minSdk 24`, Java **17**, Gradle **8.12**, AGP **8.9.1**)
- **Architecture**: **100% Native Android UI** built with **Jetpack Compose (Material 3)** and **Compose Navigation** (no WebView wrapper), featuring native Android `SpeechRecognizer` voice navigation, Compose `Canvas` real-time reactive waveforms, frosted white-glass `HubBackButton` across all module screens, and native **Firebase Auth + Cloud Firestore** sync.

---

## ✨ Key Innovations & Features

1. **🎙️ Rotating 3D Voice Command Hub** (`web_app/main_hub.html` & `MainHubScreen.kt`)
   - Interactive rotating 3D banana-farm command center orb with multi-layered sound-wave rings and radial equalizer bars driven live by microphone audio (`Web Audio API AnalyserNode` on web; `SpeechRecognizer.onRmsChanged` on Android).
   - Phonetic keyword voice routing lets farmers simply say module names (e.g., *"Planter AI"*, *"Sky Intel AI"*, *"Rentrox AI"*, *"Banana Armor AI"*, *"Nutrient Care"*, *"MarketX AI"*, *"B2C Produce Selling"*, *"User Profile"*) to jump straight to that screen.
2. **🤖 Google Gemini Vision Disease Diagnosis**
   - Analyzes uploaded/captured leaf, stem, or corm photos via **Google Gemini Vision API** (`gemini-2.5-flash`, `gemini-2.0-flash`, `gemini-1.5-flash`, `gemini-1.5-pro`) to identify pathogens and return structured stage, symptoms, chemical cures, and organic bio-treatments (with a built-in rule-based fallback database).
3. **🪟 Frosted Glass Navigation & Multilingual Support**
   - Consistent white frosted liquid-glass **Back to Farmer Central Hub** (`←`) button across every module screen (`web_app/sidebar.js` and shared `HubBackButton` composable).
   - Built-in **12 Indian Language** switcher across the web platform.

---

## 🗂️ Project Module Breakdown

| Module # | Feature Name | Web Module | Android Screen | Main Functionality |
| :---: | :--- | :--- | :--- | :--- |
| **1** | **Authentication & Security** | [`index.html`](web_app/index.html) | `AuthScreen.kt` | Firebase Auth Sign In, Sign Up, Password Reset |
| **2** | **Splash & Onboarding** | [`welcome.html`](web_app/welcome.html) | — | Animated brand splash & onboarding flow |
| **3** | **Rotating Voice Central Hub** | [`main_hub.html`](web_app/main_hub.html) | `MainHubScreen.kt` | Voice-activated 3D rotating command orb with live audio waves |
| **4** | **Planter AI & Region Suitability** | [`dashboard.html`](web_app/dashboard.html), [`region.html`](web_app/region.html) | `RegionScreen.kt` | Banana variety management (Grand Naine G9, Nendran, Poovan, Rasthali, Yelakki, Red Banana) & district soil mapping |
| **5** | **Banana Armor AI** | [`pest_watch_guidance.html`](web_app/pest_watch_guidance.html) | `PestWatchScreen.kt` | Pest Watch spray calculator, AI Leaf Disease Scanner, and NPK / Urea / SSP / MOP Nutrient Care dosage deck |
| **6** | **Sky Intel AI** | [`climate_risk.html`](web_app/climate_risk.html) | `ClimateRiskScreen.kt` | Live weather, 7-day forecast, & district climate risk scoring (`WeatherAPI` & `Open-Meteo`) |
| **7** | **Rentrox AI** | [`renting.html`](web_app/renting.html) | `RentingScreen.kt` | Farm machinery rental marketplace & agricultural crew booking |
| **8** | **Yexa AI** | [`analytics.html`](web_app/analytics.html) | `AnalyticsScreen.kt` | Expense tracking, yield forecasting, cost-benefit & ROI analytics |
| **9** | **MarketX AI** | [`market.html`](web_app/market.html) | `MarketScreen.kt` | Live APMC Mandi prices & B2B wholesale trading across Indian states |
| **10** | **B2C Produce Selling** | [`b2c_selling.html`](web_app/b2c_selling.html) | `B2CSellingScreen.kt` | Direct farmgate harvest lots & escrow trade contracts (0% broker fee) |
| **11** | **User Profile & Agri-Pass** | [`profile.html`](web_app/profile.html) | `ProfileScreen.kt` | Master farmer profile, land/bank/UPI records, live activity, & Agri-Pass export |
| **12** | **Admin Control Center** | [`admin.html`](web_app/admin.html) | `AdminDashboardScreen.kt` | Platform monitoring, user directory, and trade contract oversight |

---

## 🛠️ Tech Stack & Data Sources

- **Web Frontend**: HTML5, Vanilla CSS3 (Frosted Glassmorphism UI), JavaScript (ES6+), HTML5 Canvas, Web Audio API (`AnalyserNode`), Web Speech API (`SpeechRecognition`)
- **Android Mobile App**: Kotlin, Jetpack Compose (Material 3 + Compose Navigation), Android `SpeechRecognizer`, Gradle 8.12, Android SDK 36 (`minSdk 24`)
- **Backend & Cloud Sync**: Firebase Authentication & Cloud Firestore (real-time user, profile, listing, and contract sync across Web & Android)
- **External AI & Weather APIs**: Google Gemini Vision API, WeatherAPI, Open-Meteo API
- **Datasets & Domain Logic**: Indian state/district agricultural database (`indian_districts.json`), climate risk profiles (`climate_data.js`), banana cultivar knowledge base (`VarietyAgroDB.kt`), and precision NPK/pesticide calculators
- **Testing & CI/CD**: Node.js, Selenium WebDriver, Appium, PowerShell, GitHub Actions (`actions/deploy-pages@v4`), GitHub Pages

---

## 📊 Verified Test & Performance Results

- **Load & Performance Testing** ([`docs/LOAD_TEST_REPORT.md`](docs/LOAD_TEST_REPORT.md)): `100` concurrent virtual users over `60.03s` processed **`524,619` requests** at **`8,738.8` req/sec** (`11.35 ms` average latency, `0%` errors); follow-up audit ([`Vulnerability Test Results/executive-summary.md`](Vulnerability%20Test%20Results/executive-summary.md)) recorded **`540,382` requests** at **`8,998.5` req/sec** (`11.02 ms` average latency).
- **Selenium E2E Testing** ([`docs/SELENIUM_TESTING_REPORT.md`](docs/SELENIUM_TESTING_REPORT.md)): **`24 / 24` test cases passed (`100%`)** across 10 suites in `29.36s`.
- **Full E2E Automation Suite** ([`Test Results/Summary/summary.md`](Test%20Results/Summary/summary.md)): **`470 / 470` test cases passed (`100%`)** in `104.90s`.

---

## ⚙️ Automated GitHub Actions CI/CD Pipeline

The repository includes **8 Ordered Sequential CI/CD Workflows** ([`.github/workflows/`](.github/workflows/)):

1. **`01-web-app-tc1.yml`** — Web App Test Case 1: Baseline & 100 VU Load Testing
2. **`02-web-app-tc2.yml`** — Web App Test Case 2: Node.js Selenium E2E Automation (24 Test Cases)
3. **`03-web-app-tc3.yml`** — Web App Test Case 3: 12-Phase DevSecOps & Security Audit
4. **`04-web-app-tc4.yml`** — Web App Test Case 4: CI/CD Deployment & Live GitHub Pages Pipeline
5. **`05-android-app-tc1.yml`** — Android App Test Case 1: Android Studio App Build & APK Package
6. **`06-android-app-tc2.yml`** — Android App Test Case 2: Appium Mobile E2E Automation Suite
7. **`07-android-app-tc3.yml`** — Android App Test Case 3: Mobile App Security & Manifest Audit
8. **`08-android-app-tc4.yml`** — Android App Test Case 4: Mobile API Integration & Device Test

---

## 🌐 12 Indian Language Multilingual Engine

1. 🇬🇧 **English** (`en`)
2. 🇮🇳 **हिन्दी (Hindi)** (`hi`)
3. 🇮🇳 **বাংলা (Bengali)** (`bn`)
4. 🇮🇳 **मराठी (Marathi)** (`mr`)
5. 🇮🇳 **తెలుగు (Telugu)** (`te`)
6. 🇮🇳 **தமிழ் (Tamil)** (`ta`)
7. 🇮🇳 **ગુજરાતી (Gujarati)** (`gu`)
8. 🇮🇳 **اردو (Urdu)** (`ur`)
9. 🇮🇳 **ಕನ್ನಡ (Kannada)** (`kn`)
10. 🇮🇳 **ଓଡ଼ିଆ (Odia)** (`or`)
11. 🇮🇳 **മലയാളം (Malayalam)** (`ml`)
12. 🇮🇳 **ਪੰਜਾਬੀ (Punjabi)** (`pa`)

---

© 2026 MICROSUN AI Management. All Rights Reserved.
