package com.yourcompany.framework.tests;

import com.yourcompany.framework.base.BaseTest;
import com.yourcompany.framework.pages.CartPage;
import com.yourcompany.framework.pages.HomePage;
import com.yourcompany.framework.pages.LoginPage;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * CartTest verifies all shopping cart interactions —
 * adding items, viewing the cart, removing items, and continuing shopping.
 */
@Epic("Shopping")
@Feature("Cart")
public class CartTest extends BaseTest {

    private HomePage homePage;

    @BeforeMethod(alwaysRun = true)
    public void loginAndGoToHome() {
        homePage = new LoginPage(getPage())
                .open(config.getBaseUrl())
                .login("standard_user", "secret_sauce");
        homePage.waitUntilLoaded();
    }

    @Test(description = "Cart should be empty before any item is added")
    @Story("Empty Cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that the cart badge is absent and the cart page shows no items before the user adds anything.")
    public void testCartIsEmptyByDefault() {
        CartPage cartPage = homePage.goToCart();
        Assert.assertTrue(cartPage.isLoaded(), "Cart page should load");
        Assert.assertEquals(cartPage.getCartItemCount(), 0,
            "Cart should be empty before any item is added");
    }

    @Test(description = "Adding an item should increment the cart badge")
    @Story("Add to Cart")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies that clicking 'Add to cart' on a product updates the cart badge count to 1.")
    public void testAddItemToCart() {
        // Add first product using its data-test button
        getPage().locator("[data-test='add-to-cart-sauce-labs-backpack']").click();

        int cartCount = homePage.getCartItemCount();
        Assert.assertEquals(cartCount, 1,
            "Cart badge should show 1 after adding one item");
    }

    @Test(description = "Cart page should show the added item")
    @Story("View Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies that an item added from the products page appears correctly in the cart.")
    public void testCartShowsAddedItem() {
        getPage().locator("[data-test='add-to-cart-sauce-labs-backpack']").click();

        CartPage cartPage = homePage.goToCart();
        Assert.assertTrue(cartPage.isLoaded(), "Cart page should be loaded");
        Assert.assertEquals(cartPage.getCartItemCount(), 1,
            "Cart should contain 1 item");

        String itemName = cartPage.getFirstItemName();
        Assert.assertFalse(itemName.isBlank(), "Item name should not be blank");
    }

    @Test(description = "Removing an item from the cart should empty it")
    @Story("Remove from Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies that clicking 'Remove' on a cart item decreases the cart count to zero.")
    public void testRemoveItemFromCart() {
        getPage().locator("[data-test='add-to-cart-sauce-labs-backpack']").click();

        CartPage cartPage = homePage.goToCart();
        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Should have 1 item before removal");

        cartPage.removeFirstItem();
        Assert.assertEquals(cartPage.getCartItemCount(), 0,
            "Cart should be empty after removing the only item");
    }

    @Test(description = "Continue Shopping should return to the products page")
    @Story("Navigation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that clicking 'Continue Shopping' from the cart navigates back to the inventory.")
    public void testContinueShoppingNavigation() {
        CartPage cartPage = homePage.goToCart();
        HomePage backToHome = cartPage.continueShopping();

        Assert.assertTrue(backToHome.isLoaded(),
            "Should return to products page after clicking Continue Shopping");
    }

    @Test(description = "Cart should show item price")
    @Story("View Cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that the price is displayed correctly for an item in the cart.")
    public void testCartItemPrice() {
        getPage().locator("[data-test='add-to-cart-sauce-labs-backpack']").click();

        CartPage cartPage = homePage.goToCart();
        String price = cartPage.getFirstItemPrice();

        Assert.assertFalse(price.isBlank(), "Item price should not be blank");
        Assert.assertTrue(price.startsWith("$"), "Price should start with $. Actual: " + price);
    }
}
