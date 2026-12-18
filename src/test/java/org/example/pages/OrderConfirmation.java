package org.example.pages;

import org.example.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page component: the purchase confirmation pop-up.
 *
 * This looks like an alert but is NOT a JavaScript alert: it is HTML drawn by the
 * SweetAlert library. driver.switchTo().alert() would fail here; we find it with
 * normal locators instead.
 *
 * Its details text looks like:
 *   Id: 1234567
 *   Amount: 360 USD
 *   Card Number: 4111111111111111
 *   Name: Test User
 *   Date: 13/11/2026
 */
public class OrderConfirmation {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By title = By.cssSelector(".sweet-alert h2");
    private final By details = By.cssSelector(".sweet-alert p.lead");
    // SweetAlert ignores clicks until it adds the "visible" class, about 0.5 s after opening
    private final By okButton = By.cssSelector(".sweet-alert.visible button.confirm");

    public OrderConfirmation(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWaitSeconds")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(title));
    }

    public String getTitle() {
        return driver.findElement(title).getText().trim();
    }

    /**
     * Returns one value from the details, for example getDetail("Amount") -> "360 USD".
     * Each line has the form "Label: value".
     */
    public String getDetail(String label) {
        String allDetails = driver.findElement(details).getText();
        for (String line : allDetails.split("\\R")) {
            if (line.startsWith(label + ":")) {
                return line.substring(label.length() + 1).trim();
            }
        }
        throw new IllegalArgumentException("No '" + label + "' line in: " + allDetails);
    }

    /** Clicks OK. DemoBlaze then sends the browser to the home page. */
    public HomePage clickOk() {
        // Wait until the pop-up has finished opening and OK really accepts clicks
        wait.until(ExpectedConditions.elementToBeClickable(okButton)).click();
        wait.until(ExpectedConditions.urlContains("index.html"));
        return new HomePage(driver);
    }
}
