package com.yourcompany.framework.pages;

import com.microsoft.playwright.Page;
import com.yourcompany.framework.base.BasePage;

/**
 * HomePage represents the main application dashboard that is shown after
 * a successful login. Exposes actions and queries relevant to this screen.
 */
public class HomePage extends BasePage {

    // ── Locators ───────────────────────────────────────────────────────────
    // Use data-test attributes (unique) to avoid Playwright strict-mode violations
    private static final String PAGE_TITLE        = "[data-test='title']";
    private static final String PRODUCT_CONTAINER = "[data-test='inventory-container']";
    private static final String MENU_BUTTON        = "#react-burger-menu-btn";
    private static final String LOGOUT_LINK        = "#logout_sidebar_link";
    private static final String SHOPPING_CART_LINK = "[data-test='shopping-cart-link']";
    private static final String CART_BADGE         = ".shopping_cart_badge";
    private static final String PRODUCT_ITEMS      = "[data-test='inventory-item']";
    private static final String SORT_DROPDOWN      = "[data-test='product-sort-container']";

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * @param page Playwright Page instance for the current browser context
     */
    public HomePage(Page page) {
        super(page);
    }

    // ── Page State ─────────────────────────────────────────────────────────

    /**
     * Checks that the main product inventory container is visible,
     * confirming the home page has fully loaded.
     *
     * @return {@code true} if the page is loaded
     */
    public boolean isLoaded() {
        return isVisible(PRODUCT_CONTAINER);
    }

    /**
     * Waits for the home page to finish loading.
     *
     * @return {@code this} for fluent chaining
     */
    public HomePage waitUntilLoaded() {
        waitForElement(PRODUCT_CONTAINER);
        return this;
    }

    // ── Queries ────────────────────────────────────────────────────────────

    /**
     * Returns the visible page title text (e.g. "Products").
     *
     * @return title text string
     */
    public String getPageTitle() {
        waitForElement(PAGE_TITLE);
        return getText(PAGE_TITLE);
    }

    /**
     * Returns the count of product items rendered on the page.
     *
     * @return number of visible product cards
     */
    public int getProductCount() {
        return page.locator(PRODUCT_ITEMS).count();
    }

    /**
     * Returns the current shopping cart item count shown in the badge.
     *
     * @return cart item count, or {@code 0} when the badge is not displayed
     */
    public int getCartItemCount() {
        if (!isVisible(CART_BADGE)) return 0;
        try {
            return Integer.parseInt(getText(CART_BADGE).trim());
        } catch (NumberFormatException e) {
            log.warn("Could not parse cart badge value; returning 0");
            return 0;
        }
    }

    /**
     * Returns {@code true} if the hamburger menu button is visible.
     *
     * @return {@code true} if menu is accessible (user is authenticated)
     */
    public boolean isMenuVisible() {
        return isVisible(MENU_BUTTON);
    }

    // ── Actions ────────────────────────────────────────────────────────────

    /**
     * Sorts the product list using the sort dropdown.
     *
     * @param optionLabel visible label of the sort option (e.g. "Name (A to Z)")
     * @return {@code this} for fluent chaining
     */
    public HomePage sortProductsBy(String optionLabel) {
        log.info("Sorting products by: {}", optionLabel);
        selectDropdown(SORT_DROPDOWN, optionLabel);
        return this;
    }

    /**
     * Clicks the shopping cart icon and navigates to the cart page.
     *
     * @return a new {@link CartPage} instance
     */
    public CartPage goToCart() {
        log.info("Navigating to shopping cart");
        click(SHOPPING_CART_LINK);
        return new CartPage(page);
    }

    /**
     * Opens the side navigation menu, clicks Logout, and returns
     * the caller to the {@link LoginPage}.
     *
     * @return a new {@link LoginPage} instance
     */
    public LoginPage logout() {
        log.info("Logging out via hamburger menu");
        click(MENU_BUTTON);
        waitForElement(LOGOUT_LINK);
        click(LOGOUT_LINK);
        return new LoginPage(page);
    }
}
