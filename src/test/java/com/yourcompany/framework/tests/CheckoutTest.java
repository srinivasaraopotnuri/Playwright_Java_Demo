package com.yourcompany.framework.tests;

import com.yourcompany.framework.base.BaseTest;
import com.yourcompany.framework.pages.CartPage;
import com.yourcompany.framework.pages.CheckoutCompletePage;
import com.yourcompany.framework.pages.CheckoutInfoPage;
import com.yourcompany.framework.pages.CheckoutOverviewPage;
import com.yourcompany.framework.pages.HomePage;
import com.yourcompany.framework.pages.LoginPage;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * CheckoutTest covers the full checkout flow —
 * info entry, order overview, and order confirmation.
 */
@Epic("Shopping")
@Feature("Checkout")
public class CheckoutTest extends BaseTest {

    private CartPage cartPage;

    /** Login, add one item, and open the cart before each test. */
    @BeforeMethod(alwaysRun = true)
    public void loginAndAddItemToCart() {
        HomePage homePage = new LoginPage(getPage())
                .open(config.getBaseUrl())
                .login("standard_user", "secret_sauce");
        homePage.waitUntilLoaded();

        // Add a product and navigate to the cart
        getPage().locator("[data-test='add-to-cart-sauce-labs-backpack']").click();
        cartPage = homePage.goToCart();
        cartPage.waitUntilLoaded();
    }

    // ── Checkout Info (Step 1) ─────────────────────────────────────────────

    @Test(description = "Checkout Info page should load after clicking Checkout")
    @Story("Checkout Info")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies that clicking Checkout from the cart opens the personal info form.")
    public void testCheckoutInfoPageLoads() {
        CheckoutInfoPage infoPage = cartPage.proceedToCheckout();
        Assert.assertTrue(infoPage.isLoaded(),
            "Checkout Info page should be loaded");
    }

    @Test(description = "Empty info form submission should show a validation error")
    @Story("Checkout Info")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that submitting the checkout info form without any data shows an error.")
    public void testEmptyCheckoutInfoShowsError() {
        CheckoutInfoPage infoPage = cartPage.proceedToCheckout();
        infoPage.continueWithEmptyFields();

        Assert.assertTrue(infoPage.isErrorVisible(),
            "Validation error should appear for empty checkout info");
        Assert.assertFalse(infoPage.getErrorMessage().isBlank(),
            "Error message text should not be blank");
    }

    @Test(description = "Cancel on Checkout Info should return to cart")
    @Story("Checkout Info")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that clicking Cancel on the info page returns the user to the cart.")
    public void testCancelOnCheckoutInfoReturnsToCart() {
        CheckoutInfoPage infoPage = cartPage.proceedToCheckout();
        CartPage returnedCart = infoPage.cancel();

        Assert.assertTrue(returnedCart.isLoaded(),
            "Should return to cart page after cancelling checkout info");
    }

    // ── Checkout Overview (Step 2) ─────────────────────────────────────────

    @Test(description = "Checkout Overview page should show order summary")
    @Story("Checkout Overview")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies the order summary page loads with item total, tax, and grand total.")
    public void testCheckoutOverviewLoads() {
        CheckoutOverviewPage overviewPage = cartPage
                .proceedToCheckout()
                .fillInfoAndContinue("John", "Doe", "12345");

        Assert.assertTrue(overviewPage.isLoaded(),
            "Checkout Overview page should be loaded");
        Assert.assertEquals(overviewPage.getOrderItemCount(), 1,
            "Overview should show 1 item");
    }

    @Test(description = "Order total should include item subtotal and tax")
    @Story("Checkout Overview")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies that the item subtotal, tax, and total labels are all non-blank.")
    public void testOrderTotalsAreDisplayed() {
        CheckoutOverviewPage overviewPage = cartPage
                .proceedToCheckout()
                .fillInfoAndContinue("Jane", "Smith", "54321");

        Assert.assertFalse(overviewPage.getItemTotal().isBlank(),
            "Item total label should not be blank");
        Assert.assertFalse(overviewPage.getTax().isBlank(),
            "Tax label should not be blank");
        Assert.assertFalse(overviewPage.getTotal().isBlank(),
            "Grand total label should not be blank");
    }

    @Test(description = "Cancel on Overview should return to products page")
    @Story("Checkout Overview")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that clicking Cancel on the overview page returns to the inventory.")
    public void testCancelOnOverviewReturnsToHome() {
        CheckoutOverviewPage overviewPage = cartPage
                .proceedToCheckout()
                .fillInfoAndContinue("John", "Doe", "12345");

        HomePage homePage = overviewPage.cancel();
        Assert.assertTrue(homePage.isLoaded(),
            "Should return to products page after cancelling overview");
    }

    // ── Checkout Complete (Order Confirmation) ─────────────────────────────

    @Test(description = "Completing checkout should show the order confirmation")
    @Story("Order Confirmation")
    @Severity(SeverityLevel.BLOCKER)
    @Description("End-to-end: verifies the full checkout flow results in an order confirmation screen.")
    public void testCompleteCheckoutShowsConfirmation() {
        CheckoutCompletePage completePage = cartPage
                .proceedToCheckout()
                .fillInfoAndContinue("John", "Doe", "12345")
                .finish();

        Assert.assertTrue(completePage.isLoaded(),
            "Order confirmation page should be loaded");

        String header = completePage.getConfirmationHeader();
        Assert.assertTrue(header.toLowerCase().contains("thank you"),
            "Confirmation header should say 'Thank you'. Actual: " + header);
    }

    @Test(description = "Confirmation image should be visible after order placement")
    @Story("Order Confirmation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that the pony-express confirmation illustration is displayed.")
    public void testConfirmationImageVisible() {
        CheckoutCompletePage completePage = cartPage
                .proceedToCheckout()
                .fillInfoAndContinue("John", "Doe", "12345")
                .finish();

        Assert.assertTrue(completePage.isConfirmationImageVisible(),
            "Confirmation image should be visible");
    }

    @Test(description = "Back Home button should return to products after order")
    @Story("Order Confirmation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that 'Back Home' on the confirmation page returns to the inventory.")
    public void testBackHomeAfterOrder() {
        CheckoutCompletePage completePage = cartPage
                .proceedToCheckout()
                .fillInfoAndContinue("John", "Doe", "12345")
                .finish();

        HomePage homePage = completePage.backToHome();
        Assert.assertTrue(homePage.isLoaded(),
            "Should return to products page after clicking Back Home");
    }
}
