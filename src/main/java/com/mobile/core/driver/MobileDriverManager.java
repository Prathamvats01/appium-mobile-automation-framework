package com.mobile.core.driver;

import com.mobile.core.capabilities.CapabilityFactory;
import io.appium.java_client.android.AndroidDriver;
import lombok.extern.log4j.Log4j2;

import java.net.URL;
import java.time.Duration;

/**
 * MobileDriverManager — Thread-safe AndroidDriver lifecycle manager.
 *
 * Uses ThreadLocal so parallel Cucumber scenarios don't share state.
 * Platform (local / browserstack / lambdatest) is fully encapsulated
 * in CapabilityFactory — this class only manages driver lifecycle.
 */
@Log4j2
public final class MobileDriverManager {

    private static final ThreadLocal<AndroidDriver> DRIVER_TL = new ThreadLocal<>();

    private MobileDriverManager() {}

    public static void initDriver() {
        if (DRIVER_TL.get() != null) return;

        URL serverUrl = CapabilityFactory.getAppiumServerUrl();
        var caps      = CapabilityFactory.buildCapabilities();

        log.info("Starting Appium session | server={} | platform={}",
            serverUrl, System.getProperty("platform", "local").toUpperCase());

        AndroidDriver driver = new AndroidDriver(serverUrl, caps);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));

        DRIVER_TL.set(driver);
        log.info("Appium session started | sessionId={}", driver.getSessionId());
    }

    public static AndroidDriver getDriver() {
        AndroidDriver driver = DRIVER_TL.get();
        if (driver == null) {
            throw new IllegalStateException(
                "AndroidDriver not initialised. Call MobileDriverManager.initDriver() first.");
        }
        return driver;
    }

    public static void quitDriver() {
        AndroidDriver driver = DRIVER_TL.get();
        if (driver != null) {
            log.info("Quitting Appium session: {}", driver.getSessionId());
            driver.quit();
            DRIVER_TL.remove();
        }
    }
}
