package org.example.pages;

import org.example.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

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
    private final By productTitles = By.cssSelector("#tbodyid .card-title a");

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
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productTitles)).size();
    }
}
