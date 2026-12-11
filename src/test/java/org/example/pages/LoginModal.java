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
 * Page component: the "Log in" pop-up (Bootstrap modal #logInModal).
 * Success and failure behave differently on DemoBlaze:
 * success reloads the page (no alert); failure shows a JavaScript alert.
 * So there is one method for each outcome.
 */
public class LoginModal {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameField = By.id("loginusername");
    private final By passwordField = By.id("loginpassword");
    private final By loginButton = By.cssSelector("#logInModal .modal-footer .btn-primary");

    public LoginModal(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWaitSeconds")));
    }

    /** Valid login: the page reloads and the nav bar shows the user. */
    public NavBar loginSuccessfully(String username, String password) {
        submit(username, password);
        return new NavBar(driver);
    }

    /** Invalid login: returns the alert message, for example "Wrong password.". */
    public String loginExpectingError(String username, String password) {
        submit(username, password);
        return AlertUtils.getTextAndAccept(driver);
    }

    private void submit(String username, String password) {
        type(usernameField, username);
        type(passwordField, password);
        driver.findElement(loginButton).click();
    }

    private void type(By locator, String text) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(locator));
        field.clear();
        field.sendKeys(text);
    }
}
