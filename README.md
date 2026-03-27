# Mobile Automation Framework — Appium 2 + BDD + Cloud

> **One config flag switches between AVD, BrowserStack, and LambdaTest.**
> No code changes. No driver conditionals. Just `-Dplatform=browserstack`.

[![CI](https://github.com/prathamvats/mobile-automation-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/prathamvats/mobile-automation-framework/actions)
![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk)
![Appium](https://img.shields.io/badge/Appium-2.x-purple)
![Cucumber](https://img.shields.io/badge/Cucumber-7.15-23D96C?logo=cucumber)
![BrowserStack](https://img.shields.io/badge/BrowserStack-Ready-orange)

---

## Architecture

```
src/main/java/com/mobile/
├── core/
│   ├── driver/          MobileDriverManager  — ThreadLocal AndroidDriver
│   └── capabilities/    CapabilityFactory    — local / BrowserStack / LambdaTest
├── pages/
│   ├── BaseMobilePage   — All Appium interactions live here only
│   ├── login/           MobileLoginPage
│   ├── product/         MobileProductsPage
│   └── cart/            MobileCartPage
├── stepdefs/            Cucumber step definitions
├── hooks/               Before/After — screen recording + screenshot on failure
├── gestures/            GestureUtils — W3C Actions: swipe, scroll, longPress
└── utils/
    ├── config/          MobileConfigManager
    └── screen/          ScreenRecordingUtil — records video of every scenario

src/test/resources/
├── features/
│   ├── login/           mobile_login.feature   — 5 scenarios
│   └── product/         mobile_product.feature — 6 scenarios
├── config/
│   ├── local.properties    — AVD config
│   └── cloud.properties    — BrowserStack + LambdaTest credentials template
└── apps/
    └── DOWNLOAD_APK.md     — one curl command to get the APK
```

---

## Quick Start

### Step 1 — Download the APK (one time)
```bash
curl -L -o src/test/resources/apps/Android.SauceLabs.Mobile.Sample.app.2.7.1.apk \
  https://github.com/saucelabs/sample-app-mobile/releases/download/2.7.1/Android.SauceLabs.Mobile.Sample.app.2.7.1.apk
```

### Step 2 — Local AVD execution
```bash
# Prerequisites: Java 17, Maven, Node.js, Android Studio (with Pixel 6 API 33 AVD created)
npm install -g appium
appium driver install uiautomator2

# Start Appium in a separate terminal
appium --port 4723

# Run smoke tests
mvn clean test -Plocal -Psmoke

# Run regression
mvn clean test -Plocal -Pregression
```

### Step 3 — BrowserStack Cloud execution
```bash
# Add your credentials to src/test/resources/config/cloud.properties
# Upload APK and paste the bs:// URL in cloud.properties

mvn clean test -Pbrowserstack -Psmoke \
  -Dbs.username=YOUR_USERNAME \
  -Dbs.accesskey=YOUR_KEY \
  -Dbs.app.url=bs://YOUR_APP_URL
```

### Step 4 — LambdaTest Cloud execution
```bash
mvn clean test -Plambdatest -Psmoke \
  -Dlt.username=YOUR_USERNAME \
  -Dlt.accesskey=YOUR_KEY \
  -Dlt.app.url=lt://YOUR_APP_URL
```

---

## Test Coverage — 11 Scenarios

| Feature  | Scenarios | Tags                        |
|----------|-----------|-----------------------------|
| Login    | 5         | @smoke @regression @negative |
| Products | 6         | @smoke @regression           |

---

## Gestures Implemented (W3C Actions — Appium 2)

| Gesture       | Method                          |
|---------------|---------------------------------|
| Swipe up      | `GestureUtils.swipeUp()`        |
| Swipe down    | `GestureUtils.swipeDown()`      |
| Swipe left    | `GestureUtils.swipeLeft()`      |
| Swipe right   | `GestureUtils.swipeRight()`     |
| Scroll to el  | `GestureUtils.scrollToElement()`|
| Long press    | `GestureUtils.longPress()`      |
| Double tap    | `GestureUtils.doubleTap()`      |

---

## Screen Recording

Every scenario is recorded. On failure:
- Video attached to Allure report automatically
- MP4 saved to `target/screen-recordings/`

On success: video attached to Allure only (not saved to disk).
