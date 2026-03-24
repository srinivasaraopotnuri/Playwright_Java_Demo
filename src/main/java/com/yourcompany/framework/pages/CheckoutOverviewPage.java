package com.yourcompany.framework.pages;

import com.microsoft.playwright.Page;
import com.yourcompany.framework.base.BasePage;

/**
 * CheckoutOverviewPage — Checkout Step Two.
 * Displays the full order summary before final confirmation.
 */
public class CheckoutOverviewPage extends BasePage {

    // ── Locators ───────────────────────────────────────────────────────────
    private static final String PAGE_TITLE      = "[data-test='title']";
    private static final String CART_ITEMS      = "[data-test='inventory-item']";
    private static final String ITEM_TOTAL      = "[data-test='subtotal-label']";
    private static final String TAX_LABEL       = "[data-test='tax-label']";
    private static final String TOTAL_LABEL     = "[data-test='total-label']";
    private static final String FINISH_BTN      = "[data-test='finish']";
    private static final String CANCEL_BTN      = "[data-test='cancel']";

    public CheckoutOverviewPage(Page page) {
        super(page);
    }

    // ── Page State ─────────────────────────────────────────────────────────

    /**
     * Returns {@code true} if the "Checkout: Overview" title is visible.
     *
     * @return {@code true} if loaded
     */
    public boolean isLoaded() {
        return isVisible(PAGE_TITLE) &&
               getText(PAGE_TITLE).equals("Checkout: Overview");
    }

    // ── Queries ────────────────────────────────────────────────────────────

    /**
     * Returns the number of items listed in the order summary.
     *
     * @return item count
     */
    public int getOrderItemCount() {
        return page.locator(CART_ITEMS).count();
    }

    /**
     * Returns the item subtotal text (e.g. "Item total: $29.99").
     *
     * @return subtotal label string
     */
    public String getItemTotal() {
        return getText(ITEM_TOTAL);
    }

    /**
     * Returns the tax amount text (e.g. "Tax: $2.40").
     *
     * @return tax label string
     */
    public String getTax() {
        return getText(TAX_LABEL);
    }

    /**
     * Returns the grand total text (e.g. "Total: $32.39").
     *
     * @return total label string
     */
    public String getTotal() {
        return getText(TOTAL_LABEL);
    }

    // ── Actions ────────────────────────────────────────────────────────────

    /**
     * Clicks "Finish" to place the order.
     *
     * @return a new {@link CheckoutCompletePage} instance
     */
    public CheckoutCompletePage finish() {
        log.info("Finishing order");
        click(FINISH_BTN);
        return new CheckoutCompletePage(page);
    }

    /**
     * Cancels and returns to the products page.
     *
     * @return a new {@link HomePage} instance
     */
    public HomePage cancel() {
        log.info("Cancelling checkout overview");
        click(CANCEL_BTN);
        return new HomePage(page);
    }
}
