package com.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * WaitHelper — centralizes all WebDriver explicit waits.
 *
 * WHY Explicit over Implicit waits?
 * - Explicit: condition-specific, per-element, more precise
 * - Implicit: global, applies to every findElement, can mask real issues
 * - Mixing both can cause unpredictable timeouts
 *
 * Interview Tip: Always prefer Explicit waits. Use FluentWait for
 * polling-based scenarios (e.g., AJAX-heavy pages).
 */
public class WaitHelper {

    private static final Logger log = LogManager.getLogger(WaitHelper.class);

    private final WebDriver      driver;
    private final WebDriverWait  wait;
    private final int            timeoutSeconds;

    public WaitHelper(WebDriver driver) {
        this.driver         = driver;
        this.timeoutSeconds = ConfigReader.getInt("explicit.wait");
        this.wait           = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        log.debug("WaitHelper initialized with {}s timeout", timeoutSeconds);
    }

    public WaitHelper(WebDriver driver, int customTimeout) {
        this.driver         = driver;
        this.timeoutSeconds = customTimeout;
        this.wait           = new WebDriverWait(driver, Duration.ofSeconds(customTimeout));
    }

    // ─────────────────────────────────────────
    //  Element-based waits
    // ─────────────────────────────────────────

    public WebElement waitForVisible(WebElement element) {
        log.debug("Waiting for element to be visible");
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    public WebElement waitForVisible(By locator) {
        log.debug("Waiting for locator to be visible: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForClickable(WebElement element) {
        log.debug("Waiting for element to be clickable");
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public boolean waitForInvisibility(By locator) {
        log.debug("Waiting for element to be invisible: {}", locator);
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public boolean waitForInvisibility(WebElement element) {
        return wait.until(ExpectedConditions.invisibilityOf(element));
    }

    public WebElement waitForPresence(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    // ─────────────────────────────────────────
    //  URL / Title waits
    // ─────────────────────────────────────────

    public boolean waitForURLContains(String fragment) {
        log.debug("Waiting for URL to contain: {}", fragment);
        return wait.until(ExpectedConditions.urlContains(fragment));
    }

    public boolean waitForTitleContains(String title) {
        return wait.until(ExpectedConditions.titleContains(title));
    }

    // ─────────────────────────────────────────
    //  Text waits
    // ─────────────────────────────────────────

    public boolean waitForTextPresent(WebElement element, String text) {
        log.debug("Waiting for text '{}' in element", text);
        return wait.until(ExpectedConditions.textToBePresentInElement(element, text));
    }

    // ─────────────────────────────────────────
    //  Alert waits
    // ─────────────────────────────────────────

    public Alert waitForAlert() {
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    // ─────────────────────────────────────────
    //  Static sleep (use sparingly — last resort)
    // ─────────────────────────────────────────

    public static void hardWait(int milliseconds) {
        log.warn("Using hard wait: {}ms — consider replacing with explicit wait", milliseconds);
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
