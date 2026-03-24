package com.yourcompany.framework.pages;

import com.microsoft.playwright.Page;
import com.yourcompany.framework.base.BasePage;

/**
 * LoginPage encapsulates all UI interactions on the login screen.
 *
 * <p>Follows the Page Object Model pattern — tests should never reference raw
 * selectors directly; instead they call the fluent methods defined here.
 */
public class LoginPage extends BasePage {

    // ── Locators ───────────────────────────────────────────────────────────
    private static final String USERNAME_INPUT = "#user-name";
    private static final String PASSWORD_INPUT = "#password";
    private static final String LOGIN_BUTTON   = "#login-button";
    private static final String ERROR_MESSAGE  = "[data-test='error']";

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * @param page Playwright Page instance for the current browser context
     */
    public LoginPage(Page page) {
        super(page);
    }

    // ── Navigation ─────────────────────────────────────────────────────────

    /**
     * Navigates to the login page and waits for it to be ready.
     *
     * @param baseUrl the application base URL
     * @return {@code this} for fluent chaining
     */
    public LoginPage open(String baseUrl) {
        navigateTo(baseUrl);
        waitForElement(USERNAME_INPUT);
        log.info("Login page opened at: {}", baseUrl);
        return this;
    }

    // ── Actions ────────────────────────────────────────────────────────────

    /**
     * Fills in both credential fields and submits the login form.
     * On success, the browser will redirect to the home/dashboard page.
     *
     * @param username the account username
     * @param password the account password
     * @return a new {@link HomePage} instance (page is shared, only object changes)
     */
    public HomePage login(String username, String password) {
        log.info("Logging in as '{}'", username);
        fill(USERNAME_INPUT, username);
        fill(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
        return new HomePage(page);
    }

    /**
     * Clicks the login button without entering any credentials.
     * Use this to verify empty-form validation messages.
     *
     * @return {@code this} for fluent chaining
     */
    public LoginPage submitEmptyForm() {
        log.info("Submitting empty login form");
        click(LOGIN_BUTTON);
        return this;
    }

    /**
     * Types a value into the username field only.
     *
     * @param username username to enter
     * @return {@code this} for fluent chaining
     */
    public LoginPage enterUsername(String username) {
        fill(USERNAME_INPUT, username);
        return this;
    }

    /**
     * Types a value into the password field only.
     *
     * @param password password to enter
     * @return {@code this} for fluent chaining
     */
    public LoginPage enterPassword(String password) {
        fill(PASSWORD_INPUT, password);
        return this;
    }

    /**
     * Clicks the login submit button.
     *
     * @return {@code this} for fluent chaining
     */
    public LoginPage clickLoginButton() {
        click(LOGIN_BUTTON);
        return this;
    }

    // ── Assertions / Getters ───────────────────────────────────────────────

    /**
     * Returns the error message text displayed after a failed login attempt.
     * Waits for the element to be visible before reading its text.
     *
     * @return error message string
     */
    public String getErrorMessage() {
        waitForElement(ERROR_MESSAGE);
        return getText(ERROR_MESSAGE);
    }

    /**
     * Checks whether an error message banner is currently visible.
     *
     * @return {@code true} if the error message element is visible
     */
    public boolean isErrorVisible() {
        return isVisible(ERROR_MESSAGE);
    }

    /**
     * Checks whether the login button is present and visible (page loaded).
     *
     * @return {@code true} if the login button is visible
     */
    public boolean isLoginButtonVisible() {
        return isVisible(LOGIN_BUTTON);
    }
}
