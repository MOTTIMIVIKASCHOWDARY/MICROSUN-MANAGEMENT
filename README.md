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

## ✨ All New & Core Innovations

### 1. 🎙️ Rotating 3D Voice Command Hub (`web_app/main_hub.html` & `MainHubScreen.kt`)
- **360° Rotating Farm Diorama Orb**: Circular-cropped 3D banana command island (`voice_hub_orb.jpg`) centered beneath **Farmer Central Hub**, paired with a dashed orbital ring and expanding sonar ripples.
- **Live Reactive Sound Waves**: Multi-layered glowing cyan, emerald, and gold waveforms plus radial equalizer ticks rendered via HTML5 `<canvas>` (`Web Audio API AnalyserNode`) on Web and Jetpack Compose `Canvas` (`SpeechRecognizer.onRmsChanged`) on Android.
- **Standalone Trigger Pill (`🎙️ Tap to Speak`)**: Positioned cleanly below the orb and outer waves, showing real-time listening status, partial speech transcripts, error/retry prompts, and spoken TTS confirmation (`speechSynthesis` on Web).
- **Phonetic Voice Routing**: Smart keyword matching routes spoken commands—including regional accent variations—straight to **Planter AI**, **Sky Intel AI**, **Rentrox AI**, **Banana Armor AI** *(Pest Watch, Disease Scan, Nutrient Care)*, **Yexa AI**, **MarketX AI**, **B2C Produce Selling**, **User Profile**, **Main Hub**, and **Logout**.

### 2. 🪟 Frosted White Liquid-Glass Back Navigation (`←`)
- **Web App (`web_app/sidebar.js`)**: Automatically renders a frosted translucent white-glass `←` Back button (`#hubBackBtn`, `46×46 px`, `backdrop-filter: blur(22px)`) next to the hamburger menu across all 9 module pages, redirecting straight back to `main_hub.html`.
- **Android App (`HubBackButton` in `AppDrawer.kt`)**: Shared frosted white-glass Compose Back button placed across all 8 module screens (`Analytics`, `B2C Selling`, `Climate Risk`, `Market`, `Pest Watch`, `Profile`, `Region`, `Renting`) to return directly to `Routes.MAIN_HUB`.

### 3. 🤖 Google Gemini Vision Scanner & Precision Agronomy Calculators (`Banana Armor AI`)
- **AI Leaf Disease Scan**: Analyzes uploaded or camera-captured leaf, pseudostem, corm, or bunch photos using **Google Gemini Vision API** (`gemini-2.5-flash`, `gemini-2.0-flash`, `gemini-1.5-flash`, `gemini-1.5-pro`) to detect Black Sigatoka, Panama Wilt TR4, Bunchy Top, Anthracnose, Weevil Borer, Erwinia Soft Rot, and Burrowing Nematode with stage, pathogen class, chemical cure, and bio-cure (backed by a built-in rule-based local diagnostic catalog).
- **Nutrient Care & Dosage Deck**: Calculates pure NPK (`N`, `P`, `K`) requirements alongside commercial **Urea (46% N)**, **SSP (16% P)**, and **MOP (60% K)** quantities in kg and 50 kg bags, plus a 4-step split-application timeline—rendered with a non-wrapping summary pill and equal-height NPK cards (`NpkGaugeCard`).
- **Pest Watch Spray Calculator**: Computes per-plant fluid requirements, chemical dilution per tank, and total spray tanks needed by growth phase.

### 4. 🔐 Hardened Firebase Auth, Clean New-User Onboarding & Live Profile Sync
- **Strict Sign-In Verification**: Enforces authentic Firebase Auth credential validation with clear user feedback (*"No user found"* vs *"Incorrect password"* vs *"Network connection issue"*), plus clean re-registration support if a user was deleted from Firebase Console.
- **Empty New-User Master Profile**: Brand-new sign-ups route directly to **Farmer & Agri-Enterprise Master Profile** with blank personal fields and zero prefilled demo activity; saving redirects cleanly to **Farmer Central Hub** via a high-contrast confirmation card.
- **Session & Logout Controls**: Dedicated **Logout** buttons on Farmer Central Hub (top-right pill), Profile, and Admin Control Center cleanly sign out Firebase Auth and clear the navigation stack.

### 5. 🤝 Zero-Commission B2C Escrow, Rentals & Action Intents
- **Direct B2C Harvest & Escrow Deals**: Farmers list harvest batches directly to hotels, supermarkets, and wholesalers with `YES, COMPLETED` / `CANCEL` deal confirmation and native **UPI (`upi://pay`)**, **Dial (`tel:`)**, and **Email (`mailto:`)** intents.
- **Rentrox AI**: Tractor, tiller, drone, harvester, and agricultural crew rentals with instant WhatsApp and phone call booking.
- **Digital Agri-Pass**: Generates and exports a shareable farmer verification summary from `profile.html` / `ProfileScreen.kt`.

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
