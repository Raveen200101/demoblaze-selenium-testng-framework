package org.example.pages;

import org.example.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page object for the DemoBlaze home page (index.html).
 * Holds the page's locators and the actions a test can perform on it.
 * Tests never use By locators directly; they call these methods instead.
 */
public class HomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators (By), as in the lecture's "Page Object Model" column
    private final By brandLogo = By.id("nava");
    private final By productCards = By.cssSelector("#tbodyid .card-block");
    private final By productTitles = By.cssSelector("#tbodyid .card-title a");
    // Inside one product card (searched from the card element, not the whole page)
    private final By cardTitle = By.cssSelector(".card-title a");
    private final By cardPrice = By.tagName("h5");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWaitSeconds")));
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public boolean isBrandLogoDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(brandLogo)).isDisplayed();
    }

    /** The product grid is loaded by JavaScript after the page opens, so wait for it. */
    public int getDisplayedProductCount() {
        return waitForProductTitles().size();
    }

    /** Names of the products currently shown in the grid. */
    public List<String> getDisplayedProductNames() {
        List<String> names = new ArrayList<>();
        for (WebElement title : waitForProductTitles()) {
            names.add(title.getText().trim());
        }
        return names;
    }

    /**
     * Clicks a category in the left menu: "Phones", "Laptops" or "Monitors".
     * DemoBlaze empties the grid and rebuilds it with JavaScript, so the old
     * product elements become stale. We remember one old element, click, and
     * wait until that element is gone before reading the new list.
     */
    public void selectCategory(String categoryName) {
        WebElement firstOldProduct = waitForProductTitles().get(0);
        driver.findElement(By.linkText(categoryName)).click();
        wait.until(ExpectedConditions.stalenessOf(firstOldProduct));
        waitForProductTitles();
    }

    /** Price shown on a product's card, for example "$360". */
    public String getProductCardPrice(String productName) {
        for (WebElement card : waitForProductCards()) {
            if (card.findElement(cardTitle).getText().trim().equals(productName)) {
                return card.findElement(cardPrice).getText().trim();
            }
        }
        throw new IllegalArgumentException("Product not shown on the home page: " + productName);
    }

    /** Opens a product's detail page by clicking its name. */
    public ProductPage openProduct(String productName) {
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText(productName))).click();
        return new ProductPage(driver);
    }

    private List<WebElement> waitForProductTitles() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productTitles));
    }

    private List<WebElement> waitForProductCards() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productCards));
    }
}
