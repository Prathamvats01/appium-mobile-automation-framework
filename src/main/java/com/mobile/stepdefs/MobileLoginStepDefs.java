package com.mobile.stepdefs;

import com.mobile.pages.login.MobileLoginPage;
import com.mobile.pages.product.MobileProductsPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.extern.log4j.Log4j2;
import org.testng.Assert;

/**
 * MobileLoginStepDefs — Cucumber step definitions for login feature.
 * Steps are thin coordinators — all logic in page objects.
 */
@Log4j2
public class MobileLoginStepDefs {

    private MobileLoginPage    loginPage;
    private MobileProductsPage productsPage;

    @Given("the app is launched and login screen is visible")
    public void appLaunchedAndLoginVisible() {
        loginPage = new MobileLoginPage();
        Assert.assertTrue(loginPage.isLoaded(),
            "Login screen should be visible on app launch");
    }

    @When("the user logs in with valid mobile credentials")
    public void loginWithValidCredentials() {
        productsPage = loginPage.loginAs("standard_user", "secret_sauce");
    }

    @When("the user logs in with mobile username {string} and password {string}")
    public void loginWithCredentials(String username, String password) {
        productsPage = loginPage.loginAs(username, password);
    }

    @When("the user attempts mobile login with username {string} and password {string}")
    public void attemptLoginExpectingFailure(String username, String password) {
        loginPage.loginExpectingFailure(username, password);
    }

    @Then("the products screen should be displayed")
    public void verifyProductsScreenLoaded() {
        Assert.assertTrue(productsPage.isLoaded(),
            "Products screen should be displayed after successful login");
    }

    @Then("the mobile login error should contain {string}")
    public void verifyMobileLoginError(String expectedError) {
        Assert.assertTrue(loginPage.isErrorDisplayed(),
            "Error message should be visible");
        Assert.assertTrue(
            loginPage.getErrorMessage().contains(expectedError),
            "Error should contain: " + expectedError
                + " | Actual: " + loginPage.getErrorMessage()
        );
    }

    @Then("the user should remain on the mobile login screen")
    public void verifyRemainsOnLoginScreen() {
        Assert.assertTrue(loginPage.isLoaded(),
            "User should remain on login screen after failed login");
    }
}
