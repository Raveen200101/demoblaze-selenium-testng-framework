package org.example.tests;

import org.example.base.BaseTest;
import org.example.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Smoke tests: prove the framework can open DemoBlaze and read the home page.
 */
public class HomePageTest extends BaseTest {

    @Test(priority = 1, groups = {"smoke"}, description = "Home page opens with the expected title")
    public void homePageTitleIsStore() {
        HomePage homePage = new HomePage(driver);
        Assert.assertEquals(homePage.getPageTitle(), "STORE", "Unexpected home page title");
    }

    @Test(priority = 2, groups = {"smoke"}, description = "Brand logo and product list are shown")
    public void homePageShowsLogoAndProducts() {
        HomePage homePage = new HomePage(driver);
        Assert.assertTrue(homePage.isBrandLogoDisplayed(), "Brand logo is not displayed");
        Assert.assertTrue(homePage.getDisplayedProductCount() > 0, "No products are displayed");
    }
}
