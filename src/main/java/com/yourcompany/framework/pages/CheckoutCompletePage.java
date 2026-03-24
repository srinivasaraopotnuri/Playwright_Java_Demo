package com.yourcompany.framework.pages;

import com.microsoft.playwright.Page;
import com.yourcompany.framework.base.BasePage;

/**
 * CheckoutCompletePage — Order Confirmation screen.
 * Displayed after a successful order placement.
 */
public class CheckoutCompletePage extends BasePage {

    // ── Locators ───────────────────────────────────────────────────────────
    private static final String COMPLETE_HEADER = "[data-test='complete-header']";
    private static final String COMPLETE_TEXT   = "[data-test='complete-text']";
    private static final String PONY_IMAGE      = "[data-test='pony-express']";
    private static final String BACK_HOME_BTN   = "[data-test='back-to-products']";

    public CheckoutCompletePage(Page page) {
        super(page);
    }

    // ── Page State ─────────────────────────────────────────────────────────

    /**
     * Returns {@code true} if the order confirmation header is visible.
     *
     * @return {@code true} if the page is fully loaded
     */
    public boolean isLoaded() {
        return isVisible(COMPLETE_HEADER);
    }

    // ── Queries ────────────────────────────────────────────────────────────

    /**
     * Returns the confirmation header text (e.g. "Thank you for your order!").
     *
     * @return header text string
     */
    public String getConfirmationHeader() {
        waitForElement(COMPLETE_HEADER);
        return getText(COMPLETE_HEADER);
    }

    /**
     * Returns the confirmation body text describing dispatch details.
     *
     * @return body text string
     */
    public String getConfirmationText() {
        return getText(COMPLETE_TEXT);
    }

    /**
     * Returns {@code true} if the confirmation illustration (pony express) is visible.
     *
     * @return {@code true} if image is present
     */
    public boolean isConfirmationImageVisible() {
        return isVisible(PONY_IMAGE);
    }

    // ── Actions ────────────────────────────────────────────────────────────

    /**
     * Clicks "Back Home" to return to the products page.
     *
     * @return a new {@link HomePage} instance
     */
    public HomePage backToHome() {
        log.info("Returning to home from order confirmation");
        click(BACK_HOME_BTN);
        return new HomePage(page);
    }
}
