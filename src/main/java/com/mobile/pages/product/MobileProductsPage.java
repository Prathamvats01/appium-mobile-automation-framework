package com.mobile.pages.product;

import com.mobile.pages.BaseMobilePage;
import com.mobile.pages.cart.MobileCartPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.qameta.allure.Step;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * MobileProductsPage — Sauce Labs Demo App product catalogue screen.
 *
 * Locators use accessibility id (content-desc) first — these are the
 * most stable identifiers on Android apps.
 */
@Log4j2
public class MobileProductsPage extends BaseMobilePage {

    @AndroidFindBy(accessibility = "test-Cart")
    private WebElement cartButton;

    @AndroidFindBy(accessibility = "test-Toggle")
    private WebElement sortToggle;

    private final By PRODUCT_NAMES   = By.xpath("//*[contains(@content-desc,'test-Item title')]");
    private final By PRODUCT_PRICES  = By.xpath("//*[@content-desc='test-Price']");
    private final By ADD_TO_CART_BTN = AppiumBy.accessibilityId("test-ADD TO CART");
    private final By REMOVE_BTN      = AppiumBy.accessibilityId("test-REMOVE");
    private final By CART_BADGE      = By.xpath("//android.view.ViewGroup[@content-desc='test-Cart']/android.widget.TextView");

    @Step("Verify products screen is loaded")
    public boolean isLoaded() {
        return isDisplayed(cartButton);
    }

    @Step("Get all product names")
    public List<String> getAllProductNames() {
        return getAllTexts(PRODUCT_NAMES);
    }

    @Step("Get all product prices")
    public List<String> getAllProductPrices() {
        return getAllTexts(PRODUCT_PRICES);
    }

    @Step("Get product count")
    public int getProductCount() {
        return driver.findElements(PRODUCT_NAMES).size();
    }

    /**
     * Add first product to cart and wait for Remove button to confirm add registered.
     * Same pattern as web framework — prevents cart badge race condition.
     */
    @Step("Add first product to cart")
    public MobileProductsPage addFirstProductToCart() {
        List<WebElement> addButtons = driver.findElements(ADD_TO_CART_BTN);
        if (addButtons.isEmpty()) {
            throw new RuntimeException("No 'ADD TO CART' buttons found on screen");
        }
        tap(addButtons.get(0));
        // Wait for Remove button to confirm the item was actually added to cart
        try {
            waitForVisible(REMOVE_BTN, 5);
        } catch (Exception e) {
            log.warn("Remove button not visible after add — cart state may not have updated");
        }
        log.info("Added first product to cart");
        return this;
    }

    /**
     * Add product by index. Waits between each tap to allow DOM update.
     */
    @Step("Add product by index {index} to cart")
    public MobileProductsPage addProductToCartByIndex(int index) {
        List<WebElement> addButtons = driver.findElements(ADD_TO_CART_BTN);
        if (index >= addButtons.size()) {
            throw new RuntimeException("Product index " + index + " out of range. Found: " + addButtons.size());
        }
        tap(addButtons.get(index));
        // Brief wait for DOM to settle before next action
        try { Thread.sleep(300); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        return this;
    }

    /**
     * Get cart badge count — waits for badge to appear rather than instant isDisplayed check.
     * This prevents the race condition where the badge hasn't rendered yet after addToCart.
     */
    @Step("Get cart badge count")
    public int getCartBadgeCount() {
        try {
            waitForVisible(CART_BADGE, 5);
            return Integer.parseInt(getText(CART_BADGE));
        } catch (Exception e) {
            return 0;
        }
    }

    @Step("Open cart")
    public MobileCartPage openCart() {
        tap(cartButton);
        return new MobileCartPage();
    }

    @Step("Sort products by name ascending")
    public MobileProductsPage sortByNameAscending() {
        tap(sortToggle);
        By nameAscOption = By.xpath("//*[contains(@text,'Name (A to Z)')]");
        tap(nameAscOption);
        return this;
    }

    @Step("Sort products by price low to high")
    public MobileProductsPage sortByPrice() {
        tap(sortToggle);
        By priceOption = By.xpath("//*[contains(@text,'Price (low to high)')]");
        tap(priceOption);
        return this;
    }

    @Step("Scroll down on products screen")
    public MobileProductsPage scrollDown() {
        swipeUp();
        return this;
    }
}
