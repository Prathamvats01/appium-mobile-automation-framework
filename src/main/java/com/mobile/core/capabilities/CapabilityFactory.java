package com.mobile.core.capabilities;

import com.mobile.utils.config.MobileConfigManager;
import io.appium.java_client.android.options.UiAutomator2Options;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.MutableCapabilities;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * CapabilityFactory — Builds Appium capabilities per execution platform.
 *
 * Supported platforms (set via -Dplatform=X):
 *   local        -> Android Studio AVD (free, no credentials needed)
 *   browserstack -> BrowserStack real devices (credentials in cloud.properties)
 *   lambdatest   -> LambdaTest real devices (credentials in cloud.properties)
 *
 * Switching platforms requires ZERO code changes — just flip -Dplatform=browserstack.
 */
@Log4j2
public final class CapabilityFactory {

    private CapabilityFactory() {}

    public static URL getAppiumServerUrl() {
        String platform = System.getProperty("platform", "local").toLowerCase();
        MobileConfigManager config = MobileConfigManager.getInstance();
        try {
            return switch (platform) {
                case "browserstack" -> {
                    String user = config.get("bs.username");
                    String key  = config.get("bs.accesskey");
                    log.info("Platform: BrowserStack | user={}", user);
                    yield new URL("https://" + user + ":" + key + "@hub.browserstack.com/wd/hub");
                }
                case "lambdatest" -> {
                    String user = config.get("lt.username");
                    String key  = config.get("lt.accesskey");
                    log.info("Platform: LambdaTest | user={}", user);
                    yield new URL("https://" + user + ":" + key + "@mobile-hub.lambdatest.com/wd/hub");
                }
                default -> {
                    String url = config.get("appium.server.url", "http://127.0.0.1:4723");
                    log.info("Platform: Local Appium server | url={}", url);
                    yield new URL(url);
                }
            };
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Appium server URL", e);
        }
    }

    public static MutableCapabilities buildCapabilities() {
        String platform = System.getProperty("platform", "local").toLowerCase();
        return switch (platform) {
            case "browserstack" -> buildBrowserStackCaps();
            case "lambdatest"   -> buildLambdaTestCaps();
            default             -> buildLocalCaps();
        };
    }

    // ── LOCAL — Android Studio AVD ────────────────────────────────

    private static UiAutomator2Options buildLocalCaps() {
        MobileConfigManager config = MobileConfigManager.getInstance();
        String deviceName      = System.getProperty("deviceName",
                                   config.get("local.device.name", "Pixel_6_API_33"));
        String platformVersion = System.getProperty("platformVersion",
                                   config.get("local.platform.version", "13.0"));

        log.info("Building LOCAL caps | device={} | Android {}", deviceName, platformVersion);

        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName("Android");
        options.setPlatformVersion(platformVersion);
        options.setDeviceName(deviceName);
        options.setAutomationName("UiAutomator2");
        options.setCapability("appium:appWaitActivity", "com.swaglabsmobileapp.MainActivity");

        // APK bundled in repo — download instructions in src/test/resources/apps/DOWNLOAD_APK.md
        options.setApp(System.getProperty("user.dir") +
            "/src/test/resources/apps/Android.SauceLabs.Mobile.Sample.app.2.7.1.apk");

        // AVD auto-launch
        options.setAvd(deviceName);
        options.setAvdLaunchTimeout(Duration.ofSeconds(120));
        options.setAvdReadyTimeout(Duration.ofSeconds(90));

        // Stability
        options.setAutoGrantPermissions(true);
        options.setNoReset(false);
        options.setFullReset(false);
        options.setNewCommandTimeout(Duration.ofSeconds(90));
        options.setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(60));

        return options;
    }

    // ── BROWSERSTACK ──────────────────────────────────────────────

    private static MutableCapabilities buildBrowserStackCaps() {
        MutableCapabilities caps = new MutableCapabilities();
        MobileConfigManager config = MobileConfigManager.getInstance();

        caps.setCapability("platformName", "Android");

        MutableCapabilities bsOptions = new MutableCapabilities();
        bsOptions.setCapability("deviceName",           config.get("bs.device.name",  "Samsung Galaxy S23"));
        bsOptions.setCapability("osVersion",            config.get("bs.os.version",   "13.0"));
        bsOptions.setCapability("appUrl",               config.get("bs.app.url",      "bs://sauce-labs-demo-app"));
        bsOptions.setCapability("projectName",          "Mobile Automation Framework");
        bsOptions.setCapability("buildName",            "Build-" + System.currentTimeMillis());
        bsOptions.setCapability("sessionName",          "Sauce Labs Demo App Tests");
        bsOptions.setCapability("networkLogs",          true);
        bsOptions.setCapability("deviceLogs",           true);
        bsOptions.setCapability("video",                true);
        bsOptions.setCapability("autoGrantPermissions", true);

        caps.setCapability("bstack:options", bsOptions);
        log.info("Built BrowserStack caps | device={}", config.get("bs.device.name", "Samsung Galaxy S23"));
        return caps;
    }

    // ── LAMBDATEST ────────────────────────────────────────────────

    private static MutableCapabilities buildLambdaTestCaps() {
        MutableCapabilities caps = new MutableCapabilities();
        MobileConfigManager config = MobileConfigManager.getInstance();

        caps.setCapability("platformName",          "Android");
        caps.setCapability("deviceName",            config.get("lt.device.name",      "Galaxy S23"));
        caps.setCapability("platformVersion",       config.get("lt.platform.version", "13"));
        caps.setCapability("app",                   config.get("lt.app.url",          "lt://sauce-labs-demo-app"));
        caps.setCapability("autoGrantPermissions",  true);
        caps.setCapability("isRealMobile",          true);
        caps.setCapability("build",                 "LambdaTest Build " + System.currentTimeMillis());
        caps.setCapability("name",                  "Mobile Automation Tests");
        caps.setCapability("video",                 true);
        caps.setCapability("network",               true);
        caps.setCapability("devicelog",             true);

        log.info("Built LambdaTest caps | device={}", config.get("lt.device.name", "Galaxy S23"));
        return caps;
    }
}
