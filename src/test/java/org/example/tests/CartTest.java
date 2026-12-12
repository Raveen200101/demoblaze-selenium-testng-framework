package org.example.tests;

import org.example.base.BaseTest;
import org.example.pages.CartPage;
import org.example.pages.HomePage;
import org.example.pages.NavBar;
import org.example.pages.ProductPage;
import org.example.utils.TestDataUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Shopping cart. DemoBlaze keeps the cart on its server, so every test signs up
 * and logs in as a brand new user: the cart always starts empty and no test can
 * leave products behind for another test (test independence).
 * Prices come from the live catalogue: Samsung galaxy s6 = 360, Nokia lumia 1520 = 820.
 */
public class CartTest extends BaseTest {

    private static final String SAMSUNG = "Samsung galaxy s6";
    private static final int SAMSUNG_PRICE = 360;
    private static final String NOKIA = "Nokia lumia 1520";
    private static final int NOKIA_PRICE = 820;
    private static final String PRODUCT_ADDED = "Product added.";

    /** Precondition: a new user is signed up and logged in. Returns the username. */
    private String loginAsNewUser() {
        String username = TestDataUtils.uniqueUsername();
        NavBar navBar = new NavBar(driver);
        Assert.assertEquals(navBar.openSignUp().signUp(username, TestDataUtils.DEFAULT_PASSWORD),
                "Sign up successful.", "Precondition failed: could not create the user");
        navBar.openLogin().loginSuccessfully(username, TestDataUtils.DEFAULT_PASSWORD).getWelcomeText();
        return username;
    }

    /** Opens a product from the home page and adds it to the cart. */
    private void addProductToCart(String productName) {
        ProductPage productPage = new HomePage(driver).openProduct(productName);
        Assert.assertEquals(productPage.addToCart(), PRODUCT_ADDED, "Unexpected add-to-cart message");
        productPage.goToHomePage();
    }

    @Test(priority = 1, groups = {"smoke", "regression"},
            description = "CRT-01 Add one product to the cart")
    public void addOneProduct() {
        loginAsNewUser();
        addProductToCart(SAMSUNG);

        CartPage cart = new NavBar(driver).openCart();

        Assert.assertEquals(cart.getProductNames(), List.of(SAMSUNG), "Cart contents");
        Assert.assertEquals(cart.getProductPrices(), List.of(SAMSUNG_PRICE), "Cart price");
        Assert.assertEquals(cart.getTotal(), SAMSUNG_PRICE, "Cart total");
    }

    @Test(priority = 2, groups = {"regression"},
            description = "CRT-02 Add two different products, total is the sum")
    public void addTwoDifferentProducts() {
        loginAsNewUser();
        addProductToCart(SAMSUNG);
        addProductToCart(NOKIA);

        CartPage cart = new NavBar(driver).openCart();

        Assert.assertEquals(cart.getItemCount(), 2, "Number of cart rows");
        Assert.assertTrue(cart.getProductNames().containsAll(List.of(SAMSUNG, NOKIA)),
                "Cart contents: " + cart.getProductNames());
        int sumOfRows = cart.getProductPrices().stream().mapToInt(Integer::intValue).sum();
        Assert.assertEquals(cart.getTotal(), sumOfRows, "Total is not the sum of the rows");
        Assert.assertEquals(cart.getTotal(), SAMSUNG_PRICE + NOKIA_PRICE, "Cart total");
    }

    @Test(priority = 3, groups = {"regression"},
            description = "CRT-03 Add the same product twice, two rows")
    public void addSameProductTwice() {
        loginAsNewUser();
        ProductPage productPage = new HomePage(driver).openProduct(SAMSUNG);
        Assert.assertEquals(productPage.addToCart(), PRODUCT_ADDED);
        Assert.assertEquals(productPage.addToCart(), PRODUCT_ADDED);
        productPage.goToHomePage();

        CartPage cart = new NavBar(driver).openCart();

        // DemoBlaze has no quantity field: each add creates its own row
        Assert.assertEquals(cart.getProductNames(), List.of(SAMSUNG, SAMSUNG), "Cart contents");
        Assert.assertEquals(cart.getTotal(), SAMSUNG_PRICE * 2, "Cart total");
    }

    @Test(priority = 4, groups = {"smoke", "regression"},
            description = "CRT-04 Delete a product, total updates")
    public void deleteProductUpdatesTotal() {
        loginAsNewUser();
        addProductToCart(SAMSUNG);
        addProductToCart(NOKIA);
        CartPage cart = new NavBar(driver).openCart();
        Assert.assertEquals(cart.getItemCount(), 2, "Precondition: 2 products in the cart");

        cart.deleteProduct(SAMSUNG);

        Assert.assertEquals(cart.getProductNames(), List.of(NOKIA), "Cart contents after delete");
        Assert.assertEquals(cart.getTotal(), NOKIA_PRICE, "Cart total after delete");
    }

    @Test(priority = 5, groups = {"regression"},
            description = "CRT-05 Delete the last product, cart is empty")
    public void deleteLastProductEmptiesCart() {
        loginAsNewUser();
        addProductToCart(SAMSUNG);
        CartPage cart = new NavBar(driver).openCart();
        Assert.assertEquals(cart.getItemCount(), 1, "Precondition: 1 product in the cart");

        cart.deleteProduct(SAMSUNG);

        Assert.assertEquals(cart.getItemCount(), 0, "Cart is not empty");
        Assert.assertEquals(cart.getTotal(), 0, "Empty cart still shows a total");
    }

    @Test(priority = 6, groups = {"regression"},
            description = "CRT-06 Cart is kept after logging out and back in")
    public void cartKeptAfterLogoutAndLogin() {
        String username = loginAsNewUser();
        addProductToCart(SAMSUNG);

        NavBar navBar = new NavBar(driver);
        navBar.logout();
        navBar.waitForLoggedOutState();
        navBar.openLogin().loginSuccessfully(username, TestDataUtils.DEFAULT_PASSWORD).getWelcomeText();

        CartPage cart = navBar.openCart();

        Assert.assertEquals(cart.getProductNames(), List.of(SAMSUNG), "Cart lost after logout/login");
    }

    @Test(priority = 7, groups = {"regression"},
            description = "CRT-07 A new user starts with an empty cart")
    public void newUserHasEmptyCart() {
        loginAsNewUser();

        CartPage cart = new NavBar(driver).openCart();

        Assert.assertEquals(cart.getItemCount(), 0, "New user's cart is not empty");
        Assert.assertEquals(cart.getTotal(), 0, "New user's cart shows a total");
        Assert.assertTrue(cart.isPlaceOrderButtonDisplayed(), "Place Order button missing");
    }
}
