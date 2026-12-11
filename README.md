# 🌿 MICROSUN MANAGEMENT — Smart Banana Crop Agricultural AI System

> **All-in-One Precision Agriculture Web Platform, 100% Native Android Jetpack Compose App, Voice-Activated Command Hub & DevSecOps CI/CD Pipeline**

[![Live Application](https://img.shields.io/badge/Live%20App-GitHub%20Pages-brightgreen?style=for-the-badge&logo=github)](https://mottimivikaschowdary.github.io/MICROSUN-MANAGEMENT/)
[![GitHub Repository](https://img.shields.io/badge/GitHub-Repository-blue?style=for-the-badge&logo=github)](https://github.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT)
[![CI/CD Pipeline Status](https://img.shields.io/badge/CI%2FCD-100%25%20PASSED%20%E2%9C%85-success?style=for-the-badge&logo=githubactions)](https://github.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT/actions)
[![Android Build Status](https://img.shields.io/badge/Android%20App-Native%20Compose%20%7C%20API%2036-green?style=for-the-badge&logo=android)](android_app/)

---

## 🌐 Quick Access & Deployment Links

- 🚀 **Live Web Application**: **[https://mottimivikaschowdary.github.io/MICROSUN-MANAGEMENT/](https://mottimivikaschowdary.github.io/MICROSUN-MANAGEMENT/)**
- 🐙 **GitHub Source Repository**: **[https://github.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT](https://github.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT)**
- ⚙️ **GitHub Actions CI/CD Dashboard**: **[https://github.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT/actions](https://github.com/MOTTIMIVIKASCHOWDARY/MICROSUN-MANAGEMENT/actions)**

---

## 📋 Overview & Problem Solved

**MICROSUN MANAGEMENT** is a full-stack precision agriculture platform built for banana farmers, agricultural workers, bulk traders, hotels, and supermarket buyers.

Banana growers regularly face sudden crop diseases, unpredictable weather risks, expensive machinery rentals, regional language barriers, and middleman APMC broker commissions. MICROSUN solves these challenges in one unified system by combining **hands-free voice hub navigation**, **AI camera leaf disease diagnosis**, **precision NPK fertilizer & spray dosage calculators**, **district climate risk scoring**, **equipment & labor rentals**, **financial ROI analytics**, **live mandi prices**, and **direct zero-commission farmgate escrow trading** across **12 Indian languages**, synced live between Web and native Android.

---

## 🏗️ System Architecture

```mermaid
flowchart TD
    User["Farmer / Trader / Admin (Web Browser or Native Android App)"]
    Hub["Rotating 3D Voice Command Hub (Canvas Waveforms + Speech Engine)"]
    Modules["12 Precision Agriculture Modules (Planter, Banana Armor, Sky Intel, Rentrox, Yexa, MarketX, B2C, Profile)"]
    AI["AI & External APIs (Google Gemini Vision, WeatherAPI, Open-Meteo)"]
    Firebase["Firebase Authentication + Cloud Firestore (Real-Time Sync)"]

    User --> Hub
    Hub -->|"Phonetic Voice Routing & Frosted Glass Nav"| Modules
    Modules --> AI
    Modules --> Firebase
    Firebase -->|"Live Cross-Platform Sync"| User
```

---

## ✨ Core Platform Features & Innovations

1. **🎙️ Rotating 3D Voice Command Hub & Reactive Wave Engine** (`web_app/main_hub.html` & `MainHubScreen.kt`)
   - Circular rotating 3D banana-farm command center orb with a standalone **`🎙️ Tap to Speak`** trigger pill below the orb, dashed orbital ring, and expanding sonar ripples.
   - Real-time multi-harmonic cyan, emerald, and gold sound waves + radial equalizer bars powered by microphone audio (`Web Audio API AnalyserNode` on Web; `SpeechRecognizer.onRmsChanged` on Android).
   - Phonetic voice routing with spoken TTS feedback opens any module hands-free (*Planter AI, Sky Intel AI, Rentrox AI, Banana Armor AI, Pest Watch, Disease Scan, Nutrient Care, Yexa AI, MarketX AI, B2C Produce Selling, User Profile, Main Hub,* and *Logout*).

2. **🪟 Frosted White Liquid-Glass Unified Navigation** (`web_app/sidebar.js` & `HubBackButton` in `AppDrawer.kt`)
   - Consistent translucent white frosted-glass **Back to Farmer Central Hub (`←`)** button across every Web and Android module screen, paired with a global slide-out navigation drawer and dedicated Logout controls.

3. **🌱 Planter AI & Regional Crop Suitability** (`dashboard.html`, `region.html` / `RegionScreen.kt`)
   - Interactive banana cultivation lifecycle management (Seedling, Vegetative, Flowering, Fruiting, Ratoon) across key Indian cultivars (*Grand Naine G9, Nendran, Poovan, Rasthali, Yelakki, Red Banana*).
   - Pan-India state and district selector mapping local soil types and cultivar suitability.

4. **🤖 Banana Armor AI — Vision Disease Scanner, Pest Watch & Nutrient Care** (`pest_watch_guidance.html` / `PestWatchScreen.kt`)
   - **AI Leaf Disease Scan:** Analyzes uploaded or camera-captured leaf, stem, corm, or bunch photos using **Google Gemini Vision API** (`gemini-2.5-flash`, `gemini-2.0-flash`, `gemini-1.5-flash`, `gemini-1.5-pro`) with an offline diagnostic catalog for Black Sigatoka, Panama Wilt TR4, Bunchy Top, Anthracnose, Weevil Borer, Erwinia Soft Rot, and Burrowing Nematode—outputting severity stage, pathogen class, chemical cure, and organic bio-cure.
   - **Nutrient Care & Dosage Deck:** Computes pure **NPK (`N`, `P`, `K`)** totals, commercial **Urea (46% N)**, **SSP (16% P)**, and **MOP (60% K)** requirements in kg and 50 kg bags, plus a 4-stage split-application schedule.
   - **Pest Watch Spray Calculator:** Calculates per-plant spray fluid volume, chemical dilution per tank, and total spray tanks required by crop growth stage.

5. **⛅ Sky Intel AI — Weather & Climate Risk Intelligence** (`climate_risk.html` / `ClimateRiskScreen.kt`)
   - Live district weather telemetry, 7-day forecast (`WeatherAPI` & `Open-Meteo`), climate risk scoring, and growth-stage crop protection alerts.

6. **🚜 Rentrox AI — Machinery & Farm Labor Marketplace** (`renting.html` / `RentingScreen.kt`)
   - Peer-to-peer rental discovery, listing creation, and booking for tractors, tillers, agricultural drones, harvesters, and skilled farm labor crews with instant phone and WhatsApp booking.

7. **📈 Yexa AI — Financial Yield & ROI Analytics** (`analytics.html` / `AnalyticsScreen.kt`)
   - Farm expense tracking, cost-benefit breakdown, expected bunch yield estimation, and per-acre net profit/ROI analytics.

8. **💰 MarketX AI — Live APMC Mandi Rates & Wholesale Trading** (`market.html` / `MarketScreen.kt`)
   - Multi-state APMC mandi price discovery, demand trends, and wholesale B2B auction tracking for banana varieties.

9. **📦 B2C Produce Selling & Direct Escrow Contracts** (`b2c_selling.html` / `B2CSellingScreen.kt`)
   - Direct farmgate marketplace connecting banana growers with hotels, supermarkets, and verified bulk buyers at **0% APMC broker commission**, featuring escrow deal tracking and native **UPI (`upi://pay`)**, **Dial (`tel:`)**, and **Email (`mailto:`)** integration.

10. **👤 Master Farmer Profile & Digital Agri-Pass** (`profile.html` / `ProfileScreen.kt`)
    - Complete farmer & agri-enterprise profile storing farm size, crop variety, soil/irrigation metadata, bank/UPI payout accounts, live B2C & contract activity, and exportable **Digital Agri-Pass** credentials.

11. **🛡️ Admin Control Center, Real-Time Firebase Sync & 12 Indian Languages** (`admin.html` / `AdminDashboardScreen.kt`)
    - Platform oversight dashboard for user accounts, orders, and contracts.
    - Real-time cloud synchronization between Web and native Android via **Firebase Authentication & Cloud Firestore**, plus a **12 Indian Language** localization engine across the web platform.

---

## 📱 Native Android App (100% Kotlin + Jetpack Compose)

- **Source Code Path**: [`android_app/`](android_app/)
- **Application ID**: `com.example.microsunmanagement`
- **Main Activity**: [`MainActivity.kt`](android_app/app/src/main/java/com/example/microsunmanagement/MainActivity.kt)
- **Target & Compile SDK**: Android SDK **36** (`minSdk 24`, Java **17**, Gradle **8.12**, AGP **8.9.1**)
- **Architecture**: **100% Native Android UI** built with **Jetpack Compose (Material 3)** and **Compose Navigation** (zero WebView code or `androidx.webkit` dependency), synced live with Web via **Firebase Auth + Cloud Firestore**.

---

## 🗂️ 12-Module Ecosystem Breakdown

| Module # | Feature Name | Web Module | Android Screen | Main Functionality |
| :---: | :--- | :--- | :--- | :--- |
| **1** | **Authentication & Security** | [`index.html`](web_app/index.html) | `AuthScreen.kt` | Firebase Auth Sign In, Sign Up, Forgot Password Reset |
| **2** | **Splash & Onboarding** | [`welcome.html`](web_app/welcome.html) | — | Animated brand splash & onboarding entry |
| **3** | **Rotating Voice Central Hub** | [`main_hub.html`](web_app/main_hub.html) | `MainHubScreen.kt` | Rotating 3D Voice Command Orb, live sound waves, phonetic routing & Logout |
| **4** | **Planter AI & Region Advisory** | [`dashboard.html`](web_app/dashboard.html), [`region.html`](web_app/region.html) | `RegionScreen.kt` | Banana cultivar stages (Grand Naine G9, Nendran, Poovan, Rasthali, Yelakki, Red Banana) & district soil suitability |
| **5** | **Banana Armor AI** | [`pest_watch_guidance.html`](web_app/pest_watch_guidance.html) | `PestWatchScreen.kt` | Pest Watch spray math, Gemini Vision Leaf Disease Scan & NPK Nutrient Care deck |
| **6** | **Sky Intel AI** | [`climate_risk.html`](web_app/climate_risk.html) | `ClimateRiskScreen.kt` | Live weather, 7-day forecast & climate risk scoring (`WeatherAPI` & `Open-Meteo`) |
| **7** | **Rentrox AI** | [`renting.html`](web_app/renting.html) | `RentingScreen.kt` | Farm machinery rental & agricultural labor crew booking |
| **8** | **Yexa AI** | [`analytics.html`](web_app/analytics.html) | `AnalyticsScreen.kt` | Expense tracking, yield calculations, cost-benefit & ROI analytics |
| **9** | **MarketX AI** | [`market.html`](web_app/market.html) | `MarketScreen.kt` | Live APMC Mandi prices & B2B wholesale rates across Indian states |
| **10** | **B2C Produce Selling** | [`b2c_selling.html`](web_app/b2c_selling.html) | `B2CSellingScreen.kt` | Direct farmgate harvest lots & escrow trade contracts (0% broker fee) |
| **11** | **User Profile & Agri-Pass** | [`profile.html`](web_app/profile.html) | `ProfileScreen.kt` | Master farmer profile, land/bank/UPI records, live activity, Agri-Pass export & Logout |
| **12** | **Admin Control Center** | [`admin.html`](web_app/admin.html) | `AdminDashboardScreen.kt` | Platform monitoring, user directory, and contract oversight |

---

## 🛠️ Tech Stack & Data Sources

- **Web Frontend**: HTML5, Vanilla CSS3 (Frosted Glassmorphism UI), JavaScript (ES6+), HTML5 Canvas, Web Audio API (`AnalyserNode`), Web Speech API (`SpeechRecognition`, `speechSynthesis`)
- **Android Mobile App**: Kotlin, Jetpack Compose (Material 3 + Compose Navigation), Android `SpeechRecognizer`, Gradle 8.12, Android SDK 36 (`minSdk 24`)
- **Backend & Cloud Sync**: Firebase Authentication & Cloud Firestore (real-time cross-platform sync between Web & Android)
- **AI & External APIs**: Google Gemini Vision API, WeatherAPI, Open-Meteo API
- **Domain Datasets**: Indian state/district directory (`indian_districts.json`), climate profiles (`climate_data.js`), banana cultivar knowledge base (`VarietyAgroDB.kt`), and precision agronomy formulas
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
