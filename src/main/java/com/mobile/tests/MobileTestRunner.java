package com.mobile.tests;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * MobileTestRunner — Cucumber TestNG runner for mobile framework.
 *
 * Run modes:
 *   Local AVD:      mvn clean test -Plocal -Psmoke
 *   BrowserStack:   mvn clean test -Pbrowserstack -Pregression
 *   LambdaTest:     mvn clean test -Plambdatest -Psmoke
 */
@CucumberOptions(
    features  = "src/test/resources/features",
    glue      = {"com.mobile.stepdefs", "com.mobile.hooks"},
    tags      = "@smoke or @regression",
    plugin    = {
        "pretty",
        "html:target/cucumber-reports/mobile-cucumber.html",
        "json:target/cucumber-reports/mobile-cucumber.json",
        "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class MobileTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)   // Mobile tests run sequentially by default
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
