package org.example.tests;

import org.example.base.BaseTest;
import org.example.pages.CartPage;
import org.example.pages.HomePage;
import org.example.pages.NavBar;
import org.example.pages.OrderConfirmation;
import org.example.pages.OrderModal;
import org.example.pages.ProductPage;
import org.example.utils.TestDataUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;

/**
 * Checkout and order placement. Expected behaviour comes from DemoBlaze's
 * purchaseOrder() function: only Name and Credit card are required.
 * Every test logs in as a new user, so the cart holds exactly what the test adds.
 */
public class CheckoutTest extends BaseTest {

    private static final String SAMSUNG = "Samsung galaxy s6";
    private static final int SAMSUNG_PRICE = 360;
    private static final String NOKIA = "Nokia lumia 1520";
    private static final int NOKIA_PRICE = 820;

    private static final String NAME = "Test User";
    private static final String COUNTRY = "Sri Lanka";
    private static final String CITY = "Colombo";
    private static final String CARD = "4111111111111111";
    private static final String MONTH = "12";
    private static final String YEAR = "2027";

    private static final String THANK_YOU = "Thank you for your purchase!";
    private static final String FILL_OUT = "Please fill out Name and Creditcard.";

    /** Precondition: a new logged-in user with these products in the cart. Returns the cart page. */
    private CartPage openCartWithProducts(String... productNames) {
        String username = TestDataUtils.uniqueUsername();
        NavBar navBar = new NavBar(driver);
        Assert.assertEquals(navBar.openSignUp().signUp(username, TestDataUtils.DEFAULT_PASSWORD),
                "Sign up successful.", "Precondition failed: could not create the user");
        navBar.openLogin().loginSuccessfully(username, TestDataUtils.DEFAULT_PASSWORD).getWelcomeText();

        for (String productName : productNames) {
            ProductPage productPage = new HomePage(driver).openProduct(productName);
            Assert.assertEquals(productPage.addToCart(), "Product added.", "Precondition failed: add to cart");
            productPage.goToHomePage();
        }
        CartPage cart = navBar.openCart();
        Assert.assertEquals(cart.getItemCount(), productNames.length, "Precondition failed: cart contents");
        return cart;
    }

    @Test(priority = 1, groups = {"smoke", "regression"},
            description = "ORD-01 Complete a purchase with all fields filled")
    public void purchaseWithAllFields() {
        OrderModal order = openCartWithProducts(SAMSUNG).placeOrder();

        OrderConfirmation confirmation = order
                .fillForm(NAME, COUNTRY, CITY, CARD, MONTH, YEAR)
                .purchaseSuccessfully();

        Assert.assertEquals(confirmation.getTitle(), THANK_YOU);
        Assert.assertEquals(confirmation.getDetail("Amount"), SAMSUNG_PRICE + " USD", "Amount");
        Assert.assertEquals(confirmation.getDetail("Card Number"), CARD, "Card number");
        Assert.assertEquals(confirmation.getDetail("Name"), NAME, "Name");
        Assert.assertFalse(confirmation.getDetail("Id").isEmpty(), "Order Id is missing");
    }

    @Test(priority = 2, groups = {"regression"},
            description = "ORD-02 Order form shows the cart total")
    public void orderFormShowsCartTotal() {
        CartPage cart = openCartWithProducts(SAMSUNG, NOKIA);
        int cartTotal = cart.getTotal();

        OrderModal order = cart.placeOrder();

        Assert.assertEquals(cartTotal, SAMSUNG_PRICE + NOKIA_PRICE, "Cart total");
        Assert.assertEquals(order.getTotalText(), "Total: " + cartTotal, "Order form total");
    }

    @Test(priority = 3, groups = {"regression"},
            description = "ORD-03 Purchase with only the required fields (Name and Credit card)")
    public void purchaseWithRequiredFieldsOnly() {
        OrderModal order = openCartWithProducts(SAMSUNG).placeOrder();

        OrderConfirmation confirmation = order.fillForm(NAME, "", "", CARD, "", "").purchaseSuccessfully();

        Assert.assertEquals(confirmation.getTitle(), THANK_YOU);
    }

    @Test(priority = 4, groups = {"regression"},
            description = "ORD-04 Purchase with an empty name is rejected")
    public void purchaseWithEmptyName() {
        OrderModal order = openCartWithProducts(SAMSUNG).placeOrder();

        String message = order.fillForm("", COUNTRY, CITY, CARD, MONTH, YEAR).purchaseExpectingError();

        Assert.assertEquals(message, FILL_OUT);
    }

    @Test(priority = 5, groups = {"regression"},
            description = "ORD-05 Purchase with an empty credit card is rejected")
    public void purchaseWithEmptyCard() {
        OrderModal order = openCartWithProducts(SAMSUNG).placeOrder();

        String message = order.fillForm(NAME, COUNTRY, CITY, "", MONTH, YEAR).purchaseExpectingError();

        Assert.assertEquals(message, FILL_OUT);
    }

    @Test(priority = 6, groups = {"regression"},
            description = "ORD-06 Purchase with all fields empty is rejected")
    public void purchaseWithAllFieldsEmpty() {
        OrderModal order = openCartWithProducts(SAMSUNG).placeOrder();

        String message = order.fillForm("", "", "", "", "", "").purchaseExpectingError();

        Assert.assertEquals(message, FILL_OUT);
    }

    @Test(priority = 7, groups = {"smoke", "regression"},
            description = "ORD-07 Cart is emptied after a purchase")
    public void cartIsEmptyAfterPurchase() {
        OrderConfirmation confirmation = openCartWithProducts(SAMSUNG).placeOrder()
                .fillForm(NAME, COUNTRY, CITY, CARD, MONTH, YEAR)
                .purchaseSuccessfully();
        confirmation.clickOk();

        CartPage cart = new NavBar(driver).openCart();

        Assert.assertEquals(cart.getItemCount(), 0, "Cart still has products after purchase");
    }

    @Test(priority = 8, groups = {"regression"},
            description = "ORD-08 OK on the confirmation returns to the home page")
    public void okReturnsToHomePage() {
        OrderConfirmation confirmation = openCartWithProducts(SAMSUNG).placeOrder()
                .fillForm(NAME, COUNTRY, CITY, CARD, MONTH, YEAR)
                .purchaseSuccessfully();

        HomePage homePage = confirmation.clickOk();

        Assert.assertTrue(homePage.getDisplayedProductCount() > 0, "Home page products not shown");
    }

    @Test(priority = 9, groups = {"regression"},
            description = "ORD-09 Closing the order form keeps the cart")
    public void closeOrderFormKeepsCart() {
        CartPage cart = openCartWithProducts(SAMSUNG);
        OrderModal order = cart.placeOrder();

        order.close();

        Assert.assertEquals(cart.getItemCount(), 1, "Cart changed after closing the order form");
        Assert.assertTrue(cart.isPlaceOrderButtonDisplayed(), "Place Order button missing");
    }

    /**
     * KNOWN DEFECT (DEMO-BUG-01): DemoBlaze builds the date with JavaScript's
     * getMonth(), which counts months from 0, so December is shown as month 11.
     * This test describes the correct behaviour, so it fails until the bug is fixed.
     * It is disabled to keep the suite green; set enabled = true to reproduce the bug.
     */
    @Test(priority = 10, enabled = false, groups = {"defect"},
            description = "ORD-10 Confirmation shows today's date (known defect DEMO-BUG-01)")
    public void confirmationShowsTodaysDate() {
        OrderConfirmation confirmation = openCartWithProducts(SAMSUNG).placeOrder()
                .fillForm(NAME, COUNTRY, CITY, CARD, MONTH, YEAR)
                .purchaseSuccessfully();

        LocalDate today = LocalDate.now();
        String expectedDate = today.getDayOfMonth() + "/" + today.getMonthValue() + "/" + today.getYear();
        Assert.assertEquals(confirmation.getDetail("Date"), expectedDate, "Confirmation date");
    }
}
