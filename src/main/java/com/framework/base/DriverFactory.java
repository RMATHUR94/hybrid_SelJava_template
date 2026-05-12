package com.framework.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * DriverFactory — manages WebDriver lifecycle using ThreadLocal.
 *
 * WHY ThreadLocal?
 * In parallel test execution each thread must have its OWN WebDriver
 * instance. ThreadLocal stores a separate value per thread, preventing
 * tests from interfering with each other.
 *
 * Interview Tip: Always mention ThreadLocal when asked about parallel
 * test execution or thread-safe WebDriver management.
 */
public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    // ThreadLocal — each thread gets its own WebDriver
    private static final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    private DriverFactory() {
        // Utility class — prevent instantiation
    }

    /**
     * Initializes the WebDriver for the given browser.
     * Supported: chrome, firefox, edge
     */
    public static WebDriver initDriver(String browser) {
        log.info("Initializing WebDriver for browser: {}", browser);

        switch (browser.toLowerCase().trim()) {

            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--start-maximized");
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--disable-infobars");
                // chromeOptions.addArguments("--headless=new"); // uncomment for CI
                driverThread.set(new ChromeDriver(chromeOptions));
                break;

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                firefoxOptions.addArguments("--start-maximized");
                driverThread.set(new FirefoxDriver(firefoxOptions));
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.addArguments("--start-maximized");
                driverThread.set(new EdgeDriver(edgeOptions));
                break;

            default:
                log.error("Browser '{}' is not supported. Defaulting to Chrome.", browser);
                WebDriverManager.chromedriver().setup();
                driverThread.set(new ChromeDriver());
                break;
        }

        // Set timeouts
        getDriver().manage().timeouts()
                .implicitlyWait(Duration.ofSeconds(10))
                .pageLoadTimeout(Duration.ofSeconds(30));

        log.info("WebDriver initialized successfully: {}", getDriver().getClass().getSimpleName());
        return getDriver();
    }

    /**
     * Returns the WebDriver for the current thread.
     */
    public static WebDriver getDriver() {
        return driverThread.get();
    }

    /**
     * Quits the browser and removes from ThreadLocal to prevent memory leaks.
     * IMPORTANT: Always call remove() after quit().
     */
    public static void quitDriver() {
        if (getDriver() != null) {
            log.info("Quitting WebDriver for thread: {}", Thread.currentThread().getName());
            getDriver().quit();
            driverThread.remove(); // prevent memory leak
        }
    }
}
