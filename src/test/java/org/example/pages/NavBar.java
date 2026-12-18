package org.example.pages;

import org.example.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page component: the navigation bar shown at the top of every DemoBlaze page.
 * Like the "Header" box in the lecture's POM diagram, it is its own page object
 * so every page and test can reuse it.
 */
public class NavBar {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By signUpLink = By.id("signin2");
    private final By loginLink = By.id("login2");
    private final By logoutLink = By.id("logout2");
    private final By welcomeUser = By.id("nameofuser");
    private final By cartLink = By.id("cartur");
    private final By homeLink = By.cssSelector("a.nav-link[href='index.html']");
    private final By contactLink = By.cssSelector("a.nav-link[data-target='#exampleModal']");

    public NavBar(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWaitSeconds")));
    }

    public SignUpModal openSignUp() {
        wait.until(ExpectedConditions.elementToBeClickable(signUpLink)).click();
        return new SignUpModal(driver);
    }

    public LoginModal openLogin() {
        wait.until(ExpectedConditions.elementToBeClickable(loginLink)).click();
        return new LoginModal(driver);
    }

    /** Waits for "Welcome <username>", which DemoBlaze shows after the page reloads on login. */
    public String getWelcomeText() {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(welcomeUser, "Welcome"));
        return driver.findElement(welcomeUser).getText().trim();
    }

    public HomePage goHome() {
        wait.until(ExpectedConditions.elementToBeClickable(homeLink)).click();
        return new HomePage(driver);
    }

    public ContactModal openContact() {
        wait.until(ExpectedConditions.elementToBeClickable(contactLink)).click();
        return new ContactModal(driver);
    }

    public CartPage openCart() {
        wait.until(ExpectedConditions.elementToBeClickable(cartLink)).click();
        return new CartPage(driver);
    }

    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutLink)).click();
    }

    /** Waits until the logged-out state is shown: Log in visible, Welcome hidden. */
    public void waitForLoggedOutState() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(loginLink));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(welcomeUser));
    }

    public boolean isLoginLinkDisplayed() {
        return isDisplayed(loginLink);
    }

    public boolean isSignUpLinkDisplayed() {
        return isDisplayed(signUpLink);
    }

    public boolean isLogoutLinkDisplayed() {
        return isDisplayed(logoutLink);
    }

    public boolean isWelcomeDisplayed() {
        return isDisplayed(welcomeUser);
    }

    /** findElements returns an empty list instead of throwing when nothing matches. */
    private boolean isDisplayed(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }
}
