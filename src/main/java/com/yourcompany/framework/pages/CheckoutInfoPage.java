package com.yourcompany.framework.pages;

import com.microsoft.playwright.Page;
import com.yourcompany.framework.base.BasePage;

/**
 * CheckoutInfoPage — Checkout Step One.
 * Collects the customer's first name, last name, and postal code.
 */
public class CheckoutInfoPage extends BasePage {

    // ── Locators ───────────────────────────────────────────────────────────
    private static final String PAGE_TITLE    = "[data-test='title']";
    private static final String FIRST_NAME    = "[data-test='firstName']";
    private static final String LAST_NAME     = "[data-test='lastName']";
    private static final String POSTAL_CODE   = "[data-test='postalCode']";
    private static final String CONTINUE_BTN  = "[data-test='continue']";
    private static final String CANCEL_BTN    = "[data-test='cancel']";
    private static final String ERROR_MESSAGE = "[data-test='error']";

    public CheckoutInfoPage(Page page) {
        super(page);
    }

    // ── Page State ─────────────────────────────────────────────────────────

    /**
     * Returns {@code true} if the "Checkout: Your Information" title is visible.
     *
     * @return {@code true} if loaded
     */
    public boolean isLoaded() {
        return isVisible(PAGE_TITLE) &&
               getText(PAGE_TITLE).equals("Checkout: Your Information");
    }

    /**
     * Returns {@code true} if a validation error banner is visible.
     *
     * @return {@code true} if error is shown
     */
    public boolean isErrorVisible() {
        return isVisible(ERROR_MESSAGE);
    }

    /**
     * Returns the error message text.
     *
     * @return error string
     */
    public String getErrorMessage() {
        waitForElement(ERROR_MESSAGE);
        return getText(ERROR_MESSAGE);
    }

    // ── Actions ────────────────────────────────────────────────────────────

    /**
     * Fills all checkout info fields and continues to the order overview.
     *
     * @param firstName  customer first name
     * @param lastName   customer last name
     * @param postalCode delivery postal code
     * @return a new {@link CheckoutOverviewPage} instance
     */
    public CheckoutOverviewPage fillInfoAndContinue(String firstName,
                                                     String lastName,
                                                     String postalCode) {
        log.info("Filling checkout info: {} {} {}", firstName, lastName, postalCode);
        fill(FIRST_NAME, firstName);
        fill(LAST_NAME, lastName);
        fill(POSTAL_CODE, postalCode);
        click(CONTINUE_BTN);
        return new CheckoutOverviewPage(page);
    }

    /**
     * Clicks Continue without filling any fields (triggers validation error).
     *
     * @return {@code this} for fluent chaining
     */
    public CheckoutInfoPage continueWithEmptyFields() {
        click(CONTINUE_BTN);
        return this;
    }

    /**
     * Cancels checkout and returns to the cart.
     *
     * @return a new {@link CartPage} instance
     */
    public CartPage cancel() {
        log.info("Cancelling checkout info step");
        click(CANCEL_BTN);
        return new CartPage(page);
    }
}
