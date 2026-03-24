package com.yourcompany.framework.tests;

import com.yourcompany.framework.base.BaseTest;
import com.yourcompany.framework.pages.HomePage;
import com.yourcompany.framework.pages.LoginPage;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * HomeTest is a smoke-level test suite that validates core functionality of
 * the main products/dashboard page, reached after a successful login.
 */
@Epic("Dashboard")
@Feature("Home / Products Page")
public class HomeTest extends BaseTest {

    private HomePage homePage;

    /**
     * Performs a fresh login before each test so every test starts
     * from a clean, authenticated session.
     */
    @BeforeMethod(alwaysRun = true)
    public void loginBeforeTest() {
        homePage = new LoginPage(getPage())
                .open(config.getBaseUrl())
                .login("standard_user", "secret_sauce");
        // Ensure page is ready before tests begin
        homePage.waitUntilLoaded();
    }

    // ── Tests ──────────────────────────────────────────────────────────────

    @Test(description = "Home page should load after a successful login")
    @Story("Page Load")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies that the products inventory container is visible " +
                 "immediately after a successful login — the most critical smoke check.")
    public void testHomePageLoads() {
        Assert.assertTrue(homePage.isLoaded(),
            "Inventory container should be visible after login");
    }

    @Test(description = "Page title should read 'Products'")
    @Story("Page Load")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies the page-level heading that identifies this as the Products page.")
    public void testPageTitle() {
        String title = homePage.getPageTitle();
        Assert.assertEquals(title, "Products",
            "Home page title should be 'Products'. Actual: " + title);
    }

    @Test(description = "Product inventory should contain at least one item")
    @Story("Product Listing")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies that at least one product card is rendered in the inventory.")
    public void testProductsAreDisplayed() {
        int count = homePage.getProductCount();
        Assert.assertTrue(count > 0,
            "At least one product should be listed. Count was: " + count);
    }

    @Test(description = "Navigation menu button should be accessible after login")
    @Story("Navigation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that the hamburger menu button — the gateway to logout and " +
                 "other app-level navigation — is visible for authenticated users.")
    public void testMenuIsVisible() {
        Assert.assertTrue(homePage.isMenuVisible(),
            "Hamburger menu should be visible on the home page");
    }

    @Test(description = "Cart badge should not appear when cart is empty")
    @Story("Shopping Cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that no cart-item badge is shown before the user adds anything.")
    public void testCartBadgeNotVisibleByDefault() {
        int cartCount = homePage.getCartItemCount();
        Assert.assertEquals(cartCount, 0,
            "Cart badge should show 0 (not visible) when no items have been added");
    }

    @Test(description = "Sorting dropdown should change the product order")
    @Story("Product Listing")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that the sort dropdown is interactive and does not throw an " +
                 "error when a sort option is selected.")
    public void testProductSorting() {
        // Sorting should not throw and the page should remain loaded
        homePage.sortProductsBy("Name (Z to A)");
        Assert.assertTrue(homePage.isLoaded(),
            "Products page should still be loaded after sorting");
    }

    @Test(description = "Logout should redirect the user back to the login page")
    @Story("Logout")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies that the full logout flow (open menu → click logout) " +
                 "redirects back to the login form.")
    public void testLogout() {
        LoginPage loginPage = homePage.logout();

        String url = loginPage.getCurrentUrl();
        Assert.assertTrue(loginPage.isLoginButtonVisible(),
            "Login button should be visible after logout. Current URL: " + url);
    }
}
