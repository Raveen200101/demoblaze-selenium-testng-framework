package org.example.utils;

import org.example.config.ConfigReader;
import org.openqa.selenium.Alert;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Helpers for native JavaScript alerts (window.alert).
 * DemoBlaze reports most results this way, for example "Sign up successful.".
 * An alert is not part of the page HTML, so it cannot be found with a locator:
 * WebDriver has to switch to it.
 */
public final class AlertUtils {

    private AlertUtils() {
        // utility class: no instances
    }

    /**
     * Waits until an alert opens, reads its message and clicks OK.
     * The alert appears only after DemoBlaze's API answers, so we must wait for it.
     */
    public static String getTextAndAccept(WebDriver driver) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWaitSeconds")));
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String message = alert.getText();
        alert.accept();
        return message;
    }
}
