package org.example.pages;

import org.example.config.ConfigReader;
import org.example.utils.AlertUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page component: the "Place order" form (Bootstrap modal #orderModal) on the cart page.
 * DemoBlaze only validates Name and Credit card; the other fields are optional.
 */
public class OrderModal {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By totalLabel = By.id("totalm");
    private final By nameField = By.id("name");
    private final By countryField = By.id("country");
    private final By cityField = By.id("city");
    private final By cardField = By.id("card");
    private final By monthField = By.id("month");
    private final By yearField = By.id("year");
    private final By purchaseButton = By.cssSelector("#orderModal .modal-footer .btn-primary");
    private final By closeButton = By.cssSelector("#orderModal .modal-footer .btn-secondary");
    private final By modal = By.id("orderModal");

    public OrderModal(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWaitSeconds")));
        // The modal fades in: wait until the first field can be typed into
        wait.until(ExpectedConditions.elementToBeClickable(nameField));
    }

    /** The label above the form, for example "Total: 1180". */
    public String getTotalText() {
        return driver.findElement(totalLabel).getText().trim();
    }

    /** Fills every field. Pass "" to leave a field empty. */
    public OrderModal fillForm(String name, String country, String city, String card, String month, String year) {
        type(nameField, name);
        type(countryField, country);
        type(cityField, city);
        type(cardField, card);
        type(monthField, month);
        type(yearField, year);
        return this;
    }

    /** Valid order: DemoBlaze shows a confirmation pop-up. */
    public OrderConfirmation purchaseSuccessfully() {
        driver.findElement(purchaseButton).click();
        return new OrderConfirmation(driver);
    }

    /** Invalid order: returns the JavaScript alert message. */
    public String purchaseExpectingError() {
        driver.findElement(purchaseButton).click();
        return AlertUtils.getTextAndAccept(driver);
    }

    /** Closes the form without buying and waits until it has gone. */
    public void close() {
        driver.findElement(closeButton).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(modal));
    }

    private void type(By locator, String text) {
        WebElement field = driver.findElement(locator);
        field.clear();
        field.sendKeys(text);
    }
}
