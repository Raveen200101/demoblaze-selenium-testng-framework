package org.example.tests;

import org.example.base.BaseTest;
import org.example.pages.NavBar;
import org.example.utils.TestDataUtils;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

/**
 * Login, logout and login state. Expected messages are the ones in DemoBlaze's logIn() function.
 * Every test that needs an account creates its own, so the tests stay independent.
 */
public class LoginTest extends BaseTest {

    private static final String FILL_OUT = "Please fill out Username and Password.";

    /** Precondition helper: signs up a brand new user through the UI and returns the username. */
    private String createUser() {
        String username = TestDataUtils.uniqueUsername();
        String message = new NavBar(driver).openSignUp().signUp(username, TestDataUtils.DEFAULT_PASSWORD);
        Assert.assertEquals(message, "Sign up successful.", "Precondition failed: could not create the user");
        return username;
    }

    @Test(priority = 1, groups = {"smoke", "regression"},
            description = "LOG-01 Log in with valid credentials")
    public void loginWithValidCredentials() {
        String username = createUser();

        NavBar navBar = new NavBar(driver).openLogin().loginSuccessfully(username, TestDataUtils.DEFAULT_PASSWORD);

        // Soft assert: check the whole nav bar state and report every difference at once
        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(navBar.getWelcomeText(), "Welcome " + username, "Wrong welcome text");
        softAssert.assertTrue(navBar.isLogoutLinkDisplayed(), "Log out link not shown");
        softAssert.assertFalse(navBar.isLoginLinkDisplayed(), "Log in link still shown");
        softAssert.assertFalse(navBar.isSignUpLinkDisplayed(), "Sign up link still shown");
        softAssert.assertAll();
    }

    @Test(priority = 2, groups = {"regression"},
            description = "LOG-02 Log in with a username that does not exist")
    public void loginWithUnknownUser() {
        String message = new NavBar(driver).openLogin()
                .loginExpectingError(TestDataUtils.uniqueUsername(), TestDataUtils.DEFAULT_PASSWORD);

        Assert.assertEquals(message, "User does not exist.");
    }

    @Test(priority = 3, groups = {"regression"},
            description = "LOG-03 Log in with a wrong password")
    public void loginWithWrongPassword() {
        String username = createUser();

        String message = new NavBar(driver).openLogin().loginExpectingError(username, "Wrong@999");

        Assert.assertEquals(message, "Wrong password.");
    }

    @Test(priority = 4, groups = {"regression"},
            description = "LOG-04a Log in with an empty username")
    public void loginWithEmptyUsername() {
        String message = new NavBar(driver).openLogin().loginExpectingError("", TestDataUtils.DEFAULT_PASSWORD);

        Assert.assertEquals(message, FILL_OUT);
    }

    @Test(priority = 5, groups = {"regression"},
            description = "LOG-04b Log in with an empty password")
    public void loginWithEmptyPassword() {
        String message = new NavBar(driver).openLogin().loginExpectingError("qa_any_user", "");

        Assert.assertEquals(message, FILL_OUT);
    }

    @Test(priority = 6, groups = {"regression"},
            description = "LOG-05 Log out returns to the logged-out state")
    public void logoutReturnsToLoggedOutState() {
        String username = createUser();
        NavBar navBar = new NavBar(driver).openLogin().loginSuccessfully(username, TestDataUtils.DEFAULT_PASSWORD);
        navBar.getWelcomeText(); // wait until logged in

        navBar.logout();
        navBar.waitForLoggedOutState();

        Assert.assertTrue(navBar.isLoginLinkDisplayed(), "Log in link not shown after logout");
        Assert.assertTrue(navBar.isSignUpLinkDisplayed(), "Sign up link not shown after logout");
        Assert.assertFalse(navBar.isWelcomeDisplayed(), "Welcome text still shown after logout");
    }

    @Test(priority = 7, groups = {"regression"},
            description = "SES-01 Login state survives a page refresh")
    public void loginSurvivesPageRefresh() {
        String username = createUser();
        new NavBar(driver).openLogin().loginSuccessfully(username, TestDataUtils.DEFAULT_PASSWORD).getWelcomeText();

        driver.navigate().refresh();

        Assert.assertEquals(new NavBar(driver).getWelcomeText(), "Welcome " + username,
                "User is no longer logged in after refresh");
    }
}
