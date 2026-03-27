package com.mobile.pages;

import com.mobile.core.driver.MobileDriverManager;
import com.mobile.gestures.GestureUtils;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * BaseMobilePage — Abstract parent for all mobile Page Objects.
 *
 * All Appium interactions live here — page classes use protected
 * helper methods only, never raw driver calls.
 */
@Log4j2
public abstract class BaseMobilePage {

    protected AndroidDriver       driver;
    protected FluentWait<AndroidDriver> wait;

    private static final int TIMEOUT_SEC  = 15;
    private static final int POLL_MS      = 300;

    protected BaseMobilePage() {
        this.driver = MobileDriverManager.getDriver();
        this.wait   = new FluentWait<>(driver)
            .withTimeout(Duration.ofSeconds(TIMEOUT_SEC))
            .pollingEvery(Duration.ofMillis(POLL_MS))
            .ignoring(NoSuchElementException.class);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    // ─────────────────────────────────────────────────────────────
    //  Core interactions
    // ─────────────────────────────────────────────────────────────

    protected void tap(WebElement element) {
        waitForVisible(element).click();
        log.debug("Tapped: {}", element);
    }

    protected void tap(By locator) {
        waitForVisible(locator).click();
    }

    protected void typeText(WebElement element, String text) {
        waitForVisible(element);
        element.clear();
        element.sendKeys(text);
        log.debug("Typed '{}' into element", text);
    }

    protected void typeText(By locator, String text) {
        WebElement el = waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    protected String getText(WebElement element) {
        return waitForVisible(element).getText().trim();
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText().trim();
    }

    protected List<String> getAllTexts(By locator) {
        return driver.findElements(locator).stream()
            .map(e -> e.getText().trim())
            .collect(Collectors.toList());
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisible(locator, 3).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected void hideKeyboard() {
        try {
            driver.hideKeyboard();
        } catch (Exception e) {
            log.debug("Keyboard not visible or already hidden");
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  Wait helpers
    // ─────────────────────────────────────────────────────────────

    protected WebElement waitForVisible(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForVisible(By locator, int timeoutSec) {
        return new FluentWait<>(driver)
            .withTimeout(Duration.ofSeconds(timeoutSec))
            .pollingEvery(Duration.ofMillis(POLL_MS))
            .ignoring(NoSuchElementException.class)
            .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void waitForTextInElement(By locator, String text) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    // ─────────────────────────────────────────────────────────────
    //  Gesture shortcuts
    // ─────────────────────────────────────────────────────────────

    protected void swipeUp()    { GestureUtils.swipeUp(); }
    protected void swipeDown()  { GestureUtils.swipeDown(); }
    protected void swipeLeft()  { GestureUtils.swipeLeft(); }
    protected void swipeRight() { GestureUtils.swipeRight(); }

    protected void scrollToElement(WebElement element) {
        GestureUtils.scrollToElement(element);
    }

    protected void longPress(WebElement element) {
        GestureUtils.longPress(element);
    }

    // ─────────────────────────────────────────────────────────────
    //  App helpers
    // ─────────────────────────────────────────────────────────────

    protected String getCurrentActivity() {
        return driver.currentActivity();
    }

    protected void pressBack() {
        driver.navigate().back();
        log.debug("Pressed back");
    }
}
