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
 * Page component: the "Sign up" pop-up (Bootstrap modal #signInModal).
 * The modal fades in, so fields are only typed into once they are clickable.
 */
public class SignUpModal {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameField = By.id("sign-username");
    private final By passwordField = By.id("sign-password");
    private final By signUpButton = By.cssSelector("#signInModal .modal-footer .btn-primary");
    private final By modal = By.id("signInModal");

    public SignUpModal(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWaitSeconds")));
    }

    /**
     * Fills in the form, clicks Sign up and returns the alert message DemoBlaze shows,
     * for example "Sign up successful." or "This user already exist.".
     */
    public String signUp(String username, String password) {
        type(usernameField, username);
        type(passwordField, password);
        driver.findElement(signUpButton).click();
        String message = AlertUtils.getTextAndAccept(driver);
        if (message.equals("Sign up successful.")) {
            // On success DemoBlaze closes the modal. Wait for that, so the
            // test continues from a clean page state.
            wait.until(ExpectedConditions.invisibilityOfElementLocated(modal));
        }
        return message;
    }

    /** clear() first, because a reopened modal can still hold the previous values. */
    private void type(By locator, String text) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(locator));
        field.clear();
        field.sendKeys(text);
    }
}
