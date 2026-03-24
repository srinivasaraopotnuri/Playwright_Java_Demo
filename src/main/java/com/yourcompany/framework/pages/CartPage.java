package com.yourcompany.framework.pages;

import com.microsoft.playwright.Page;
import com.yourcompany.framework.base.BasePage;

/**
 * CartPage encapsulates all UI interactions on the Shopping Cart screen.
 * Reached by clicking the cart icon from any inventory page.
 */
public class CartPage extends BasePage {

    // ── Locators ───────────────────────────────────────────────────────────
    private static final String PAGE_TITLE       = "[data-test='title']";
    private static final String CART_ITEMS       = "[data-test='inventory-item']";
    private static final String ITEM_NAME        = "[data-test='inventory-item-name']";
    private static final String ITEM_PRICE       = "[data-test='inventory-item-price']";
    private static final String REMOVE_BUTTON    = "[data-test^='remove-']";
    private static final String CONTINUE_SHOPPING= "[data-test='continue-shopping']";
    private static final String CHECKOUT_BUTTON  = "[data-test='checkout']";

    public CartPage(Page page) {
        super(page);
    }

    // ── Page State ─────────────────────────────────────────────────────────

    /**
     * Waits for the cart page to fully load.
     *
     * @return {@code this} for fluent chaining
     */
    public CartPage waitUntilLoaded() {
        waitForElement(PAGE_TITLE);
        return this;
    }

    /**
     * Returns {@code true} if the page title "Your Cart" is visible.
     *
     * @return {@code true} if loaded
     */
    public boolean isLoaded() {
        return isVisible(PAGE_TITLE) && getText(PAGE_TITLE).equals("Your Cart");
    }

    // ── Queries ────────────────────────────────────────────────────────────

    /**
     * Returns the number of items currently in the cart.
     *
     * @return item count (0 if empty)
     */
    public int getCartItemCount() {
        return page.locator(CART_ITEMS).count();
    }

    /**
     * Returns the name of the first cart item.
     *
     * @return item name string
     */
    public String getFirstItemName() {
        return page.locator(ITEM_NAME).first().innerText();
    }

    /**
     * Returns the price of the first cart item.
     *
     * @return price string (e.g. "$9.99")
     */
    public String getFirstItemPrice() {
        return page.locator(ITEM_PRICE).first().innerText();
    }

    /**
     * Returns {@code true} if the cart has at least one item.
     *
     * @return {@code true} if not empty
     */
    public boolean hasItems() {
        return getCartItemCount() > 0;
    }

    // ── Actions ────────────────────────────────────────────────────────────

    /**
     * Removes the first item from the cart.
     *
     * @return {@code this} for fluent chaining
     */
    public CartPage removeFirstItem() {
        log.info("Removing first item from cart");
        page.locator(REMOVE_BUTTON).first().click();
        return this;
    }

    /**
     * Clicks "Continue Shopping" and returns to the products page.
     *
     * @return a new {@link HomePage} instance
     */
    public HomePage continueShopping() {
        log.info("Continuing shopping");
        click(CONTINUE_SHOPPING);
        return new HomePage(page);
    }

    /**
     * Clicks "Checkout" to proceed to the checkout flow.
     *
     * @return a new {@link CheckoutInfoPage} instance
     */
    public CheckoutInfoPage proceedToCheckout() {
        log.info("Proceeding to checkout");
        click(CHECKOUT_BUTTON);
        return new CheckoutInfoPage(page);
    }
}
