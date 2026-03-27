package com.mobile.pages.login;

import com.mobile.pages.BaseMobilePage;
import com.mobile.pages.product.MobileProductsPage;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.qameta.allure.Step;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * MobileLoginPage — Sauce Labs Demo App login screen.
 *
 * Locator priority:
 *   1. accessibility id  (most stable — semantic, not visual)
 *   2. resource-id       (second choice — unique per screen)
 *   3. XPath             (last resort only)
 *
 * Target APK: Android.SauceLabs.Mobile.Sample.app.2.7.1.apk
 * Download: https://github.com/saucelabs/sample-app-mobile/releases
 */
@Log4j2
public class MobileLoginPage extends BaseMobilePage {

    // ── Locators — accessibility id first ──────────────────────
    @AndroidFindBy(accessibility = "test-Username")
    private WebElement usernameField;

    @AndroidFindBy(accessibility = "test-Password")
    private WebElement passwordField;

    @AndroidFindBy(accessibility = "test-LOGIN")
    private WebElement loginButton;

    // Error container (resource-id fallback)
    private final By ERROR_MESSAGE =
        By.xpath("//*[@content-desc='test-Error message']/child::*[1]");

    private final By ERROR_CONTAINER =
        By.xpath("//*[contains(@content-desc,'test-Error message')]");

    // ── Page actions ────────────────────────────────────────────

    @Step("Enter username: {username}")
    public MobileLoginPage enterUsername(String username) {
        typeText(usernameField, username);
        hideKeyboard();
        return this;
    }

    @Step("Enter password")
    public MobileLoginPage enterPassword(String password) {
        typeText(passwordField, password);
        hideKeyboard();
        return this;
    }

    @Step("Tap Login button")
    public MobileProductsPage tapLogin() {
        tap(loginButton);
        return new MobileProductsPage();
    }

    @Step("Login as '{username}'")
    public MobileProductsPage loginAs(String username, String password) {
        return enterUsername(username)
              .enterPassword(password)
              .tapLogin();
    }

    @Step("Login and expect failure")
    public MobileLoginPage loginExpectingFailure(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        tap(loginButton);
        return this;
    }

    // ── Assertions ──────────────────────────────────────────────

    @Step("Verify login page is loaded")
    public boolean isLoaded() {
        return isDisplayed(usernameField) && isDisplayed(loginButton);
    }

    @Step("Is error message displayed?")
    public boolean isErrorDisplayed() {
        return isDisplayed(ERROR_CONTAINER);
    }

    @Step("Get error message text")
    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }
}
