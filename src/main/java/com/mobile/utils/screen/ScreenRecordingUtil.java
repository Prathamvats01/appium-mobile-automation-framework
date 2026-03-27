package com.mobile.utils.screen;

import com.mobile.core.driver.MobileDriverManager;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.screenrecording.CanRecordScreen;
import io.qameta.allure.Allure;
import lombok.extern.log4j.Log4j2;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

/**
 * ScreenRecordingUtil — Starts/stops screen recording and attaches to Allure.
 * Uses Appium's built-in screen recording API.
 */
@Log4j2
public final class ScreenRecordingUtil {

    private static final String VIDEO_DIR = "target/screen-recordings/";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenRecordingUtil() {}

    public static void startRecording() {
        try {
            ((CanRecordScreen) MobileDriverManager.getDriver()).startRecordingScreen();
            log.debug("Screen recording started");
        } catch (Exception e) {
            log.warn("Could not start screen recording: {}", e.getMessage());
        }
    }

    public static void stopAndSave(String scenarioName, boolean failed) {
        try {
            String base64Video = ((CanRecordScreen) MobileDriverManager.getDriver())
                .stopRecordingScreen();

            if (base64Video == null || base64Video.isEmpty()) {
                log.debug("No screen recording data");
                return;
            }

            byte[] videoBytes = Base64.getDecoder().decode(base64Video);

            // Always attach to Allure
            Allure.addAttachment("Screen Recording — " + scenarioName,
                "video/mp4", new ByteArrayInputStream(videoBytes), "mp4");

            // Save to disk on failure
            if (failed) {
                Path dir  = Paths.get(VIDEO_DIR);
                Files.createDirectories(dir);
                String fileName = scenarioName.replaceAll("[^a-zA-Z0-9_\\-]", "_")
                    + "_" + LocalDateTime.now().format(FMT) + ".mp4";
                Files.write(dir.resolve(fileName), videoBytes);
                log.info("Failure video saved: {}/{}", VIDEO_DIR, fileName);
            }
        } catch (Exception e) {
            log.warn("Could not save screen recording: {}", e.getMessage());
        }
    }
}
