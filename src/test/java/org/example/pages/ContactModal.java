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
 * Page component: the "New message" contact form (Bootstrap modal #exampleModal).
 * DemoBlaze's send() function shows an alert and reloads the page; it does not
 * validate the fields or send the message anywhere.
 */
public class ContactModal {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By emailField = By.id("recipient-email");
    private final By nameField = By.id("recipient-name");
    private final By messageField = By.id("message-text");
    private final By sendButton = By.cssSelector("#exampleModal .modal-footer .btn-primary");
    private final By modal = By.id("exampleModal");

    public ContactModal(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWaitSeconds")));
        wait.until(ExpectedConditions.elementToBeClickable(emailField));
    }

    /** Fills the form (pass "" to leave a field empty), clicks Send message and returns the alert text. */
    public String sendMessage(String email, String name, String message) {
        type(emailField, email);
        type(nameField, name);
        type(messageField, message);
        driver.findElement(sendButton).click();
        return AlertUtils.getTextAndAccept(driver);
    }

    public boolean isClosed() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(modal));
    }

    private void type(By locator, String text) {
        WebElement field = driver.findElement(locator);
        field.clear();
        field.sendKeys(text);
    }
}
