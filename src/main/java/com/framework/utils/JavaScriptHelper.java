package com.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * JavaScriptHelper — executes JavaScript via Selenium's JavascriptExecutor.
 *
 * Use when:
 * - Selenium can't click a hidden/overlapping element
 * - Need to scroll to element
 * - Need to set value on non-interactable fields
 * - Want to highlight elements for debugging
 *
 * Interview Tip: JavascriptExecutor is an interface; cast your WebDriver
 * to it. executeScript() runs synchronously; executeAsyncScript() for async JS.
 */
public class JavaScriptHelper {

    private static final Logger log = LogManager.getLogger(JavaScriptHelper.class);
    private final JavascriptExecutor js;

    public JavaScriptHelper(WebDriver driver) {
        this.js = (JavascriptExecutor) driver;
    }

    /** Clicks element using JS — bypasses overlapping elements */
    public void clickByJS(WebElement element) {
        log.debug("JS click on element");
        js.executeScript("arguments[0].click();", element);
    }

    /** Scrolls element into the visible viewport */
    public void scrollToElement(WebElement element) {
        log.debug("Scrolling to element");
        js.executeScript("arguments[0].scrollIntoView({behavior:'smooth', block:'center'});", element);
    }

    /** Scrolls to top of the page */
    public void scrollToTop() {
        js.executeScript("window.scrollTo(0, 0);");
    }

    /** Scrolls to bottom of the page */
    public void scrollToBottom() {
        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    /** Sets value directly on input field (for hidden/read-only fields) */
    public void setValue(WebElement element, String value) {
        log.debug("Setting value via JS: {}", value);
        js.executeScript("arguments[0].value = arguments[1];", element, value);
    }

    /** Highlights element with a red border — useful for debugging */
    public void highlight(WebElement element) {
        js.executeScript("arguments[0].style.border='3px solid red';", element);
    }

    /** Removes highlight from element */
    public void removeHighlight(WebElement element) {
        js.executeScript("arguments[0].style.border='';", element);
    }

    /** Returns page title using JS */
    public String getTitle() {
        return (String) js.executeScript("return document.title;");
    }

    /** Waits for page load state to be 'complete' */
    public boolean isPageLoaded() {
        String state = (String) js.executeScript("return document.readyState;");
        return "complete".equals(state);
    }
}
