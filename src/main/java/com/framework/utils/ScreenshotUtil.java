package com.framework.utils;

import com.framework.base.DriverFactory;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ScreenshotUtil — captures browser screenshots on test failure.
 *
 * Screenshots are saved to: screenshots/<testName>_<timestamp>.png
 * The path is returned so ExtentReports can attach it to the report.
 *
 * Interview Tip: TakesScreenshot is a Selenium interface implemented
 * by RemoteWebDriver (parent of ChromeDriver, FirefoxDriver, etc.).
 * Cast WebDriver to TakesScreenshot before calling getScreenshotAs().
 */
public class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final String SCREENSHOT_DIR =
            System.getProperty("user.dir") + "/screenshots/";

    private ScreenshotUtil() { /* utility class */ }

    /**
     * Captures a screenshot and saves it to the screenshots/ folder.
     *
     * @param testName used as part of the filename
     * @return absolute path to the saved screenshot
     */
    public static String capture(String testName) {
        String timestamp  = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName   = testName + "_" + timestamp + ".png";
        String filePath   = SCREENSHOT_DIR + fileName;

        try {
            // Cast WebDriver to TakesScreenshot
            TakesScreenshot ts = (TakesScreenshot) DriverFactory.getDriver();
            File src           = ts.getScreenshotAs(OutputType.FILE);
            File dest          = new File(filePath);

            // Create directory if it doesn't exist
            FileUtils.forceMkdirParent(dest);
            FileUtils.copyFile(src, dest);

            log.info("Screenshot saved: {}", filePath);

        } catch (IOException e) {
            log.error("Failed to save screenshot for test: {}", testName, e);
        } catch (Exception e) {
            log.error("Unexpected error capturing screenshot: {}", e.getMessage());
        }

        return filePath;
    }
}
