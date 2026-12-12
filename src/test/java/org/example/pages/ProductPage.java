package org.example.pages;

import org.example.config.ConfigReader;
import org.example.utils.AlertUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page object for a product detail page (prod.html?idp_=<id>).
 * The name, price and description are loaded by JavaScript, so every read waits first.
 */
public class ProductPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By productName = By.cssSelector("#tbodyid h2.name");
    private final By productPrice = By.cssSelector("#tbodyid h3.price-container");
    private final By productDescription = By.cssSelector("#more-information p");
    private final By addToCartButton = By.linkText("Add to cart");
    private final By brandLogo = By.id("nava");

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWaitSeconds")));
    }

    public String getProductName() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(productName)).getText().trim();
    }

    /**
     * The page shows "$360 *includes tax". We return only "$360"
     * so it can be compared with the price on the home page card.
     */
    public String getProductPrice() {
        String fullText = wait.until(ExpectedConditions.visibilityOfElementLocated(productPrice)).getText();
        return fullText.split("\\s+")[0].trim();
    }

    public String getProductDescription() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(productDescription)).getText().trim();
    }

    /**
     * Clicks "Add to cart" and returns DemoBlaze's alert message:
     * "Product added." for a logged-in user, "Product added" for a guest.
     */
    public String addToCart() {
        wait.until(ExpectedConditions.elementToBeClickable(addToCartButton)).click();
        return AlertUtils.getTextAndAccept(driver);
    }

    public boolean isAddToCartButtonDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(addToCartButton)).isDisplayed();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** Clicks the PRODUCT STORE logo, which links back to the home page. */
    public HomePage goToHomePage() {
        driver.findElement(brandLogo).click();
        return new HomePage(driver);
    }
}
