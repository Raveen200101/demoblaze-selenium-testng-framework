package org.example.base;

import org.example.config.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Common setup and teardown for every test class.
 * Each test method gets a fresh browser, so tests do not share cookies,
 * login state or cart contents (test independence).
 */
public class BaseTest {

    protected WebDriver driver;
    protected String browser;

    /**
     * @param browserParameter the "browser" parameter of the current &lt;test&gt; in testng.xml.
     *                         testng.xml runs every module once in Chrome and once in Edge.
     *                         When a test class is run on its own (no testng.xml), TestNG passes
     *                         null (@Optional) and the browser comes from config.properties or -Dbrowser.
     */
    @Parameters("browser")
    @BeforeMethod
    public void setUp(@Optional String browserParameter) {
        browser = (browserParameter != null ? browserParameter : ConfigReader.get("browser")).toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless");

        // Plain browser selection: one switch, no factory classes.
        switch (browser) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080");
                }
                driver = new ChromeDriver(options);
            }
            case "edge" -> {
                // Edge is Chromium-based, so it takes the same command-line arguments as Chrome
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080");
                }
                driver = new EdgeDriver(options);
            }
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless", "--width=1920", "--height=1080");
                }
                driver = new FirefoxDriver(options);
            }
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser
                    + ". Use chrome, edge or firefox.");
        }

        // Lecture step guide: open browser, maximize, navigate to the base URL.
        // Headless browsers have no screen to maximize to (maximize() would shrink the
        // window to 800x600), so headless runs keep the 1920x1080 size set above.
        if (!headless) {
            driver.manage().window().maximize();
        }
        driver.get(ConfigReader.get("baseUrl"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        // quit() closes every window and ends the WebDriver session
        if (driver != null) {
            driver.quit();
        }
    }

    public WebDriver getDriver() {
        return driver;
    }

    public String getBrowser() {
        return browser;
    }
}
