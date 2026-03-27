package com.mobile.pages.cart;

import com.mobile.pages.BaseMobilePage;
import io.appium.java_client.AppiumBy;
import io.qameta.allure.Step;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;

import java.util.List;

/**
 * MobileCartPage — Sauce Labs Demo App cart screen.
 */
@Log4j2
public class MobileCartPage extends BaseMobilePage {

    private final By CART_ITEMS      = By.xpath("//*[@content-desc='test-Item']");
    private final By ITEM_TITLES     = By.xpath("//*[@content-desc='test-Item title']");
    private final By CHECKOUT_BUTTON = AppiumBy.accessibilityId("test-CHECKOUT");
    private final By CONTINUE_BTN    = AppiumBy.accessibilityId("test-CONTINUE SHOPPING");
    private final By REMOVE_BUTTONS  = AppiumBy.accessibilityId("test-REMOVE");

    @Step("Verify cart screen is loaded")
    public boolean isLoaded() {
        return isDisplayed(CHECKOUT_BUTTON);
    }

    @Step("Get cart item count")
    public int getItemCount() {
        return driver.findElements(CART_ITEMS).size();
    }

    @Step("Get all item names in cart")
    public List<String> getItemNames() {
        return getAllTexts(ITEM_TITLES);
    }

    @Step("Verify cart is empty")
    public boolean isEmpty() {
        return getItemCount() == 0;
    }

    @Step("Tap Checkout button")
    public void tapCheckout() {
        tap(CHECKOUT_BUTTON);
        log.info("Navigated to checkout");
    }

    @Step("Tap Continue Shopping")
    public void tapContinueShopping() {
        tap(CONTINUE_BTN);
    }
}
