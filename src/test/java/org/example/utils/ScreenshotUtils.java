package org.example.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Saves browser screenshots into the project's screenshots/ folder.
 * screenshots/ is listed in .gitignore, so images are never committed.
 */
public final class ScreenshotUtils {

    private static final Path SCREENSHOT_DIR = Paths.get("screenshots");

    private ScreenshotUtils() {
        // utility class: no instances
    }

    /**
     * Captures the current browser window and saves it as screenshots/<fileName>.png.
     * TakesScreenshot is the Selenium interface every browser driver implements.
     *
     * @return the saved file's absolute path
     */
    public static Path capture(WebDriver driver, String fileName) throws IOException {
        File tempFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Files.createDirectories(SCREENSHOT_DIR);
        Path target = SCREENSHOT_DIR.resolve(fileName + ".png");
        Files.copy(tempFile.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        return target.toAbsolutePath();
    }
}
