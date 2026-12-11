package org.example.tests;

import org.example.base.BaseTest;
import org.example.pages.NavBar;
import org.example.utils.TestDataUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * User registration. Expected messages are the ones in DemoBlaze's register() function.
 */
public class SignUpTest extends BaseTest {

    private static final String SUCCESS = "Sign up successful.";
    private static final String USER_EXISTS = "This user already exist.";
    private static final String FILL_OUT = "Please fill out Username and Password.";

    @Test(priority = 1, groups = {"smoke", "regression"},
            description = "REG-01 Sign up with a new unique username")
    public void signUpWithNewUser() {
        String message = new NavBar(driver).openSignUp()
                .signUp(TestDataUtils.uniqueUsername(), TestDataUtils.DEFAULT_PASSWORD);

        Assert.assertEquals(message, SUCCESS);
    }

    @Test(priority = 2, groups = {"regression"},
            description = "REG-02 Sign up with a username that already exists")
    public void signUpWithExistingUser() {
        String username = TestDataUtils.uniqueUsername();
        NavBar navBar = new NavBar(driver);
        // Precondition: the user exists
        Assert.assertEquals(navBar.openSignUp().signUp(username, TestDataUtils.DEFAULT_PASSWORD), SUCCESS,
                "Precondition failed: could not create the user");
        // DemoBlaze ignores a click on "Sign up" for a few seconds after the modal
        // closes (Bootstrap is still finishing its animation). Reloading the page
        // gives a clean start, like a second visitor trying the same name.
        driver.navigate().refresh();

        String message = navBar.openSignUp().signUp(username, TestDataUtils.DEFAULT_PASSWORD);

        Assert.assertEquals(message, USER_EXISTS);
    }

    @Test(priority = 3, groups = {"regression"},
            description = "REG-03 Sign up with an empty username")
    public void signUpWithEmptyUsername() {
        String message = new NavBar(driver).openSignUp().signUp("", TestDataUtils.DEFAULT_PASSWORD);

        Assert.assertEquals(message, FILL_OUT);
    }

    @Test(priority = 4, groups = {"regression"},
            description = "REG-04 Sign up with an empty password")
    public void signUpWithEmptyPassword() {
        String message = new NavBar(driver).openSignUp().signUp(TestDataUtils.uniqueUsername(), "");

        Assert.assertEquals(message, FILL_OUT);
    }
}
