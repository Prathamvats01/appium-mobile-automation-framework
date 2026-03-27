package com.mobile.hooks;

import com.mobile.core.driver.MobileDriverManager;
import com.mobile.utils.screen.ScreenRecordingUtil;
import com.mobile.utils.screenshot.MobileScreenshotUtil;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.ByteArrayInputStream;

/**
 * MobileHooks — Cucumber lifecycle hooks for mobile tests.
 *
 * @Before      -> init driver, start screen recording, log scenario info
 * @AfterStep   -> screenshot on each failed step (precise failure capture)
 * @After       -> log result + URL/activity, stop recording, quit driver
 */
@Log4j2
public class MobileHooks {

    private static final String LINE = "========================================";

    @Before(order = 1)
    public void setUp(Scenario scenario) {
        log.info(LINE);
        log.info("MOBILE SCENARIO : {}", scenario.getName());
        log.info("Tags            : {}", scenario.getSourceTagNames());
        log.info("Platform        : {}", System.getProperty("platform", "local").toUpperCase());
        log.info(LINE);

        MobileDriverManager.initDriver();
        ScreenRecordingUtil.startRecording();
    }

    @AfterStep
    public void afterStep(Scenario scenario) {
        // Capture screenshot at the exact moment of each failed step
        if (scenario.isFailed()) {
            captureScreenshot(scenario, "Step Failure");
        }
    }

    @After(order = 1)
    public void tearDown(Scenario scenario) {
        boolean failed = scenario.isFailed();

        if (failed) {
            log.error("SCENARIO FAILED : {}", scenario.getName());
            log.error("Current Activity: {}", safeGetActivity());
            captureScreenshot(scenario, "Final Failure Screenshot");
        }

        // Stop recording — attaches to Allure always, saves MP4 to disk on failure
        ScreenRecordingUtil.stopAndSave(scenario.getName(), failed);

        String status = failed ? "FAILED" : "PASSED";
        log.info(LINE);
        log.info("SCENARIO {}  : {}", status, scenario.getName());
        log.info(LINE);

        MobileDriverManager.quitDriver();
    }

    // ── Helpers ───────────────────────────────────────────────────

    private void captureScreenshot(Scenario scenario, String label) {
        try {
            byte[] bytes = ((TakesScreenshot) MobileDriverManager.getDriver())
                .getScreenshotAs(OutputType.BYTES);

            // 1. Embed in Cucumber HTML report
            scenario.attach(bytes, "image/png", label + ": " + scenario.getName());

            // 2. Attach to Allure report
            Allure.addAttachment(label, "image/png",
                new ByteArrayInputStream(bytes), "png");

            // 3. Save to disk for direct file access
            String filePath = MobileScreenshotUtil.save(bytes, scenario.getName());
            log.info("Screenshot saved: {}", filePath);

        } catch (Exception e) {
            log.error("Screenshot capture failed: {}", e.getMessage());
        }
    }

    private String safeGetActivity() {
        try { return MobileDriverManager.getDriver().currentActivity(); }
        catch (Exception e) { return "unavailable"; }
    }
}
