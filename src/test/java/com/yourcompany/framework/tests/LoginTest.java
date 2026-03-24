package com.yourcompany.framework.tests;

import com.yourcompany.framework.base.BaseTest;
import com.yourcompany.framework.pages.LoginPage;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * LoginTest covers all authentication scenarios on the login screen.
 *
 * <p>The suite targets <a href="https://www.saucedemo.com">SauceDemo</a>,
 * a purpose-built test application, so these tests run against a real site
 * without any mocking required.
 */
@Epic("Authentication")
@Feature("Login Page")
public class LoginTest extends BaseTest {

    // The page object is per-test (re-created by @BeforeMethod each time)
    private LoginPage loginPage;

    /**
     * Opens the login page before every test method.
     * {@code BaseTest#setUp} has already launched the browser at this point.
     */
    @BeforeMethod(alwaysRun = true)
    public void openLoginPage() {
        loginPage = new LoginPage(getPage()).open(config.getBaseUrl());
    }

    // ── Tests ──────────────────────────────────────────────────────────────

    @Test(description = "Valid credentials should redirect to the products page")
    @Story("Valid Login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies that a user who enters correct credentials is redirected " +
                 "to the home/products page and the inventory container is visible.")
    public void testValidLogin() {
        var homePage = loginPage.login("standard_user", "secret_sauce");
        Assert.assertTrue(homePage.isLoaded(),
            "Products page should be loaded after a valid login");
    }

    @Test(description = "Invalid credentials should display an error message")
    @Story("Invalid Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies that logging in with wrong credentials keeps the user on " +
                 "the login page and shows an appropriate error banner.")
    public void testInvalidLogin() {
        loginPage.login("invalid_user", "wrong_password");

        Assert.assertTrue(loginPage.isErrorVisible(),
            "Error message should appear for invalid credentials");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isBlank(),
            "Error message text should not be empty");
        Assert.assertTrue(errorMsg.toLowerCase().contains("username and password"),
            "Error should mention username/password mismatch. Actual: " + errorMsg);
    }

    @Test(description = "Submitting empty form should show a validation error")
    @Story("Form Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that clicking the Login button without entering any " +
                 "credentials triggers a client-side or server-side validation error.")
    public void testEmptyFormSubmission() {
        loginPage.submitEmptyForm();

        Assert.assertTrue(loginPage.isErrorVisible(),
            "Validation error should appear for an empty form submission");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isBlank(), "Error message should not be blank");
    }

    @Test(description = "Valid username + wrong password should show an error")
    @Story("Invalid Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies that entering the correct username but an incorrect " +
                 "password does not grant access and shows an error.")
    public void testValidUsernameInvalidPassword() {
        loginPage
            .enterUsername("standard_user")
            .enterPassword("wrong_password")
            .clickLoginButton();

        Assert.assertTrue(loginPage.isErrorVisible(),
            "Error should be displayed for a wrong password");
    }

    @Test(description = "Login page URL should match expected base URL")
    @Story("Page Load")
    @Severity(SeverityLevel.MINOR)
    @Description("Verifies that the login page URL is the configured base URL.")
    public void testLoginPageUrl() {
        String currentUrl = loginPage.getCurrentUrl();
        Assert.assertFalse(currentUrl.isBlank(), "Current URL should not be blank");
        Assert.assertTrue(currentUrl.startsWith(config.getBaseUrl()),
            "URL should start with the base URL. Actual: " + currentUrl);
    }

    @Test(description = "Login page should be visible (login button present)")
    @Story("Page Load")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Smoke check that the login form renders and the submit button is visible.")
    public void testLoginPageIsVisible() {
        Assert.assertTrue(loginPage.isLoginButtonVisible(),
            "Login button should be visible on the login page");
    }
}
