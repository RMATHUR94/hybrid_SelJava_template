package com.framework.base;

import com.framework.utils.ConfigReader;
import com.framework.utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * BaseTest — parent class for all test classes.
 *
 * Responsibilities:
 * 1. Initialize WebDriver before each test (@BeforeMethod)
 * 2. Navigate to application URL
 * 3. Capture screenshot on test failure
 * 4. Quit driver after each test (@AfterMethod)
 *
 * All test classes MUST extend BaseTest.
 *
 * Interview Tip: BaseTest implements the "Template Method" design pattern —
 * the setup/teardown skeleton is defined here; child classes fill in test logic.
 */
public class BaseTest {

    private static final Logger log = LogManager.getLogger(BaseTest.class);

    /**
     * @Parameters reads browser & env from testng.xml.
     * @Optional provides defaults if not supplied.
     */
    @Parameters({"browser", "env"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("chrome") String browser,
                      @Optional("qa")     String env) {

        log.info("========== TEST SETUP START ==========");
        log.info("Browser : {}", browser);
        log.info("Env     : {}", env);

        // Override with Maven -D system property if provided
        String browserToUse = System.getProperty("browser", browser);
        String envToUse     = System.getProperty("env",     env);

        WebDriver driver = DriverFactory.initDriver(browserToUse);

        String url = ConfigReader.getURL(envToUse);
        log.info("Navigating to URL: {}", url);
        driver.get(url);

        log.info("========== TEST SETUP COMPLETE ==========");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        log.info("========== TEST TEARDOWN START ==========");

        // Screenshot on failure
        if (result.getStatus() == ITestResult.FAILURE) {
            log.warn("Test FAILED: {}. Capturing screenshot...", result.getName());
            ScreenshotUtil.capture(result.getName());
        }

        DriverFactory.quitDriver();
        log.info("========== TEST TEARDOWN COMPLETE ==========");
    }

    /**
     * Convenience method — child classes can call getDriver() directly.
     */
    public WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}
