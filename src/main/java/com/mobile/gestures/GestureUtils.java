package com.mobile.gestures;

import com.mobile.core.driver.MobileDriverManager;
import io.appium.java_client.android.AndroidDriver;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * GestureUtils — Appium 2.x W3C Actions gesture library.
 *
 * Appium 2 deprecated TouchAction in favour of W3C Pointer Actions.
 * Every gesture here uses the W3C standard — works on real devices,
 * AVD, BrowserStack, and LambdaTest.
 *
 * Gestures: swipeUp, swipeDown, swipeLeft, swipeRight,
 *            scrollToElement, longPress, doubleTap, pinchZoom
 */
@Log4j2
public final class GestureUtils {

    private GestureUtils() {}

    private static AndroidDriver driver() {
        return MobileDriverManager.getDriver();
    }

    // ─────────────────────────────────────────────────────────────
    //  Swipe gestures (W3C Pointer Actions)
    // ─────────────────────────────────────────────────────────────

    public static void swipeUp() {
        Dimension size   = driver().manage().window().getSize();
        int startX = size.width / 2;
        int startY = (int) (size.height * 0.80);
        int endY   = (int) (size.height * 0.20);
        swipe(startX, startY, startX, endY, 600);
        log.debug("Swiped UP");
    }

    public static void swipeDown() {
        Dimension size   = driver().manage().window().getSize();
        int startX = size.width / 2;
        int startY = (int) (size.height * 0.20);
        int endY   = (int) (size.height * 0.80);
        swipe(startX, startY, startX, endY, 600);
        log.debug("Swiped DOWN");
    }

    public static void swipeLeft() {
        Dimension size   = driver().manage().window().getSize();
        int startX = (int) (size.width * 0.80);
        int startY = size.height / 2;
        int endX   = (int) (size.width * 0.20);
        swipe(startX, startY, endX, startY, 600);
        log.debug("Swiped LEFT");
    }

    public static void swipeRight() {
        Dimension size   = driver().manage().window().getSize();
        int startX = (int) (size.width * 0.20);
        int startY = size.height / 2;
        int endX   = (int) (size.width * 0.80);
        swipe(startX, startY, endX, startY, 600);
        log.debug("Swiped RIGHT");
    }

    /**
     * Scroll down until an element is visible (max 5 attempts).
     */
    public static void scrollToElement(WebElement element) {
        int attempts = 0;
        while (attempts < 5) {
            try {
                if (element.isDisplayed()) {
                    log.debug("Element found after {} scroll(s)", attempts);
                    return;
                }
            } catch (Exception ignored) {}
            swipeUp();
            attempts++;
        }
        log.warn("Element not found after {} scroll attempts", attempts);
    }

    /**
     * Scroll using Appium mobile:scrollGesture command (faster on Android).
     */
    public static void scrollDownInElement(WebElement container) {
        Point     loc  = container.getLocation();
        Dimension size = container.getSize();

        driver().executeScript("mobile: scrollGesture", Map.of(
            "left",      loc.x,
            "top",       loc.y,
            "width",     size.width,
            "height",    size.height,
            "direction", "down",
            "percent",   0.75
        ));
    }

    // ─────────────────────────────────────────────────────────────
    //  Tap gestures
    // ─────────────────────────────────────────────────────────────

    public static void longPress(WebElement element) {
        Point loc = element.getLocation();
        Dimension size = element.getSize();
        int centerX = loc.x + size.width / 2;
        int centerY = loc.y + size.height / 2;

        PointerInput  finger   = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence      sequence = new Sequence(finger, 1)
            .addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), centerX, centerY))
            .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
            .addAction(finger.createPointerMove(Duration.ofMillis(1500),
                PointerInput.Origin.viewport(), centerX, centerY))
            .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver().perform(List.of(sequence));
        log.debug("Long pressed element at ({}, {})", centerX, centerY);
    }

    public static void doubleTap(WebElement element) {
        Point loc = element.getLocation();
        Dimension size = element.getSize();
        int centerX = loc.x + size.width / 2;
        int centerY = loc.y + size.height / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence sequence = new Sequence(finger, 1)
            .addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), centerX, centerY))
            .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
            .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()))
            .addAction(finger.createPointerMove(Duration.ofMillis(100),
                PointerInput.Origin.viewport(), centerX, centerY))
            .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
            .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver().perform(List.of(sequence));
        log.debug("Double tapped element");
    }

    // ─────────────────────────────────────────────────────────────
    //  Internal helper
    // ─────────────────────────────────────────────────────────────

    private static void swipe(int startX, int startY, int endX, int endY, int durationMs) {
        PointerInput finger   = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence     sequence = new Sequence(finger, 1)
            .addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), startX, startY))
            .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
            .addAction(finger.createPointerMove(Duration.ofMillis(durationMs),
                PointerInput.Origin.viewport(), endX, endY))
            .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver().perform(List.of(sequence));
    }
}
