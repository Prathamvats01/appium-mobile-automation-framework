package com.mobile.stepdefs;

import com.mobile.pages.cart.MobileCartPage;
import com.mobile.pages.product.MobileProductsPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.extern.log4j.Log4j2;
import org.testng.Assert;

/**
 * MobileProductStepDefs — Cucumber steps for product catalogue and cart.
 * Steps are thin coordinators — all logic lives in page objects.
 */
@Log4j2
public class MobileProductStepDefs {

    private MobileProductsPage productsPage;
    private MobileCartPage     cartPage;

    @Given("the user is logged in on the mobile app")
    public void userLoggedInOnMobileApp() {
        productsPage = new com.mobile.pages.login.MobileLoginPage()
            .loginAs("standard_user", "secret_sauce");
        Assert.assertTrue(productsPage.isLoaded(),
            "Must be on products screen after login");
    }

    @Then("the products screen should show at least {int} products")
    public void verifyMinimumProductCount(int minCount) {
        int actual = productsPage.getProductCount();
        Assert.assertTrue(actual >= minCount,
            "Expected at least " + minCount + " products, found: " + actual);
    }

    @When("the user adds the first product to cart")
    public void addFirstProductToCart() {
        productsPage.addFirstProductToCart();
    }

    @When("the user adds {int} products to the cart")
    public void addMultipleProductsToCart(int count) {
        for (int i = 0; i < count; i++) {
            productsPage.addProductToCartByIndex(i);
        }
    }

    @Then("the cart badge count should be {int}")
    public void verifyCartBadgeCount(int expectedCount) {
        Assert.assertEquals(productsPage.getCartBadgeCount(), expectedCount,
            "Cart badge count should be " + expectedCount);
    }

    @When("the user opens the mobile cart")
    public void openMobileCart() {
        cartPage = productsPage.openCart();
        Assert.assertTrue(cartPage.isLoaded(), "Cart screen should be loaded");
    }

    @Then("the mobile cart should contain {int} items")
    public void verifyMobileCartCount(int expectedCount) {
        Assert.assertEquals(cartPage.getItemCount(), expectedCount,
            "Cart should contain " + expectedCount + " items");
    }

    @Then("the mobile cart should not be empty")
    public void verifyCartNotEmpty() {
        Assert.assertFalse(cartPage.isEmpty(), "Cart should not be empty");
    }

    @When("the user sorts mobile products by name")
    public void sortMobileProductsByName() {
        productsPage.sortByNameAscending();
    }

    @And("the user scrolls down on the products screen")
    public void scrollDownOnProducts() {
        productsPage.scrollDown();
    }
}
