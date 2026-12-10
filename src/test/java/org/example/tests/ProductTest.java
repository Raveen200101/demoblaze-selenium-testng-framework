package org.example.tests;

import org.example.base.BaseTest;
import org.example.pages.HomePage;
import org.example.pages.ProductPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Product browsing and product details.
 * Expected products come from DemoBlaze's live catalogue (checked 2026-12-10).
 */
public class ProductTest extends BaseTest {

    @Test(priority = 1, groups = {"regression"},
            description = "HP-03a Phones category shows phones only")
    public void phonesCategoryShowsPhones() {
        HomePage homePage = new HomePage(driver);
        homePage.selectCategory("Phones");

        List<String> products = homePage.getDisplayedProductNames();
        Assert.assertTrue(products.contains("Samsung galaxy s6"), "Phone missing. Shown: " + products);
        Assert.assertFalse(products.contains("MacBook Pro"), "Laptop shown under Phones: " + products);
    }

    @Test(priority = 2, groups = {"regression"},
            description = "HP-03b Laptops category shows laptops only")
    public void laptopsCategoryShowsLaptops() {
        HomePage homePage = new HomePage(driver);
        homePage.selectCategory("Laptops");

        List<String> products = homePage.getDisplayedProductNames();
        Assert.assertTrue(products.contains("MacBook Pro"), "Laptop missing. Shown: " + products);
        Assert.assertFalse(products.contains("Samsung galaxy s6"), "Phone shown under Laptops: " + products);
    }

    @Test(priority = 3, groups = {"regression"},
            description = "HP-03c Monitors category shows monitors only")
    public void monitorsCategoryShowsMonitors() {
        HomePage homePage = new HomePage(driver);
        homePage.selectCategory("Monitors");

        List<String> products = homePage.getDisplayedProductNames();
        Assert.assertTrue(products.contains("Apple monitor 24"), "Monitor missing. Shown: " + products);
        Assert.assertTrue(products.contains("ASUS Full HD"), "Monitor missing. Shown: " + products);
        Assert.assertFalse(products.contains("Samsung galaxy s6"), "Phone shown under Monitors: " + products);
    }

    @Test(priority = 4, groups = {"smoke", "regression"},
            description = "PRD-01 Product page name and price match the home page card")
    public void productDetailsMatchHomePageCard() {
        String productName = "Samsung galaxy s6";
        HomePage homePage = new HomePage(driver);
        String cardPrice = homePage.getProductCardPrice(productName);

        ProductPage productPage = homePage.openProduct(productName);

        Assert.assertTrue(productPage.getCurrentUrl().contains("prod.html"), "Product page did not open");
        Assert.assertEquals(productPage.getProductName(), productName, "Wrong product name");
        Assert.assertEquals(productPage.getProductPrice(), cardPrice, "Price differs from the home page card");
        Assert.assertFalse(productPage.getProductDescription().isEmpty(), "Description is empty");
        Assert.assertTrue(productPage.isAddToCartButtonDisplayed(), "Add to cart button is missing");
    }

    @Test(priority = 5, groups = {"regression"},
            description = "PRD-02 Open a product from a category and check its details")
    public void openLaptopFromCategory() {
        String productName = "MacBook Pro";
        HomePage homePage = new HomePage(driver);
        homePage.selectCategory("Laptops");
        String cardPrice = homePage.getProductCardPrice(productName);

        ProductPage productPage = homePage.openProduct(productName);

        Assert.assertEquals(productPage.getProductName(), productName, "Wrong product name");
        Assert.assertEquals(productPage.getProductPrice(), cardPrice, "Price differs from the category card");
    }

    @Test(priority = 6, groups = {"regression"},
            description = "PRD-03 Logo on a product page returns to the home page")
    public void logoReturnsToHomePage() {
        HomePage homePage = new HomePage(driver);
        ProductPage productPage = homePage.openProduct("Nokia lumia 1520");
        productPage.getProductName(); // make sure the product page has loaded

        HomePage backHome = productPage.goToHomePage();

        Assert.assertTrue(backHome.getDisplayedProductCount() > 0, "Products not shown after returning home");
        Assert.assertEquals(backHome.getPageTitle(), "STORE", "Not back on the home page");
    }
}
