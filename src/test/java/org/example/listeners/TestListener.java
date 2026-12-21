package org.example.listeners;

import org.example.base.BaseTest;
import org.example.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * TestNG listener: TestNG calls these methods automatically on test events.
 * Registered once in testng.xml (<listeners>), so no test class needs to change.
 *
 * Order for a failing test:
 *   @BeforeMethod -> @Test fails -> onTestFailure() -> @AfterMethod (driver.quit())
 * The browser is still open in onTestFailure(), which is why the screenshot is taken here.
 */
public class TestListener implements ITestListener {

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("[START] " + testName(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("[PASS]  " + testName(result) + " (" + durationSeconds(result) + " s)");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("[FAIL]  " + testName(result) + " (" + durationSeconds(result) + " s)");
        System.out.println("        Reason: " + result.getThrowable().getMessage());
        takeScreenshot(result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("[SKIP]  " + testName(result));
    }

    /** Called after all tests in one <test> block of testng.xml have run. */
    @Override
    public void onFinish(ITestContext context) {
        int passed = context.getPassedTests().size();
        int failed = context.getFailedTests().size();
        int skipped = context.getSkippedTests().size();
        System.out.println("==== " + context.getName() + ": total " + (passed + failed + skipped)
                + ", passed " + passed + ", failed " + failed + ", skipped " + skipped + " ====");
    }

    private void takeScreenshot(ITestResult result) {
        // The running test object is a BaseTest subclass, which owns the WebDriver
        if (!(result.getInstance() instanceof BaseTest test) || test.getDriver() == null) {
            System.out.println("        No browser available, screenshot skipped");
            return;
        }
        WebDriver driver = test.getDriver();
        String fileName = screenshotName(result, test.getBrowser());
        try {
            Path file = ScreenshotUtils.capture(driver, fileName);
            System.out.println("        Screenshot: " + file);
            // Adds a clickable link to the TestNG HTML report for this test
            Reporter.setCurrentTestResult(result);
            Reporter.log("<a href='" + file.toUri() + "' target='_blank'>Failure screenshot: " + fileName + "</a>");
        } catch (Exception e) {
            // A screenshot problem must never hide the real test failure
            System.out.println("        Screenshot failed: " + e.getMessage());
        }
    }

    /** For example "LoginTest_loginWithEmptyFields_LOG-04b_edge_20261220_061500". */
    private String screenshotName(ITestResult result, String browser) {
        String name = result.getTestClass().getRealClass().getSimpleName() + "_" + result.getMethod().getMethodName();
        String testId = dataDrivenTestId(result);
        if (testId != null) {
            name += "_" + testId;
        }
        if (browser != null) {
            name += "_" + browser;
        }
        name += "_" + LocalDateTime.now().format(TIMESTAMP);
        return name.replaceAll("[^A-Za-z0-9_-]", "_"); // keep the file name safe on every OS
    }

    /** Data-driven tests pass their test case ID as the first parameter (see TestDataProvider). */
    private String dataDrivenTestId(ITestResult result) {
        Object[] parameters = result.getParameters();
        if (parameters.length > 0 && parameters[0] instanceof String id && id.matches("[A-Z]+-\\d+[a-z]?")) {
            return id;
        }
        return null;
    }

    /** For example "LoginTest.loginWithEmptyFields [LOG-04b] (edge)". */
    private String testName(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        String testId = dataDrivenTestId(result);
        if (testId != null) {
            name += " [" + testId + "]";
        }
        // The browser parameter of the <test> block in testng.xml (null when run without testng.xml)
        String browser = result.getTestContext().getCurrentXmlTest().getParameter("browser");
        return browser == null ? name : name + " (" + browser + ")";
    }

    private String durationSeconds(ITestResult result) {
        return String.format("%.1f", (result.getEndMillis() - result.getStartMillis()) / 1000.0);
    }
}
