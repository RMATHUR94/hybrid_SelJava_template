package com.framework.base;

import com.framework.utils.JavaScriptHelper;
import com.framework.utils.WaitHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

/**
 * BasePage — parent class for all Page Object classes.
 *
 * Provides common Selenium actions that every page can use:
 * click, type, getText, select dropdown, etc.
 *
 * Interview Tip: BasePage follows the "Page Object Model" (POM) pattern
 * combined with inheritance to avoid code duplication across page classes.
 */
public class BasePage {

    protected WebDriver   driver;
    protected WaitHelper  waitHelper;
    protected JavaScriptHelper jsHelper;

    private static final Logger log = LogManager.getLogger(BasePage.class);

    public BasePage(WebDriver driver) {
        this.driver    = driver;
        this.waitHelper = new WaitHelper(driver);
        this.jsHelper   = new JavaScriptHelper(driver);
        PageFactory.initElements(driver, this); // inject @FindBy fields
    }

    // ─────────────────────────────────────────
    //  Core Actions
    // ─────────────────────────────────────────

    protected void click(WebElement element) {
        waitHelper.waitForClickable(element);
        log.debug("Clicking element: {}", element);
        element.click();
    }

    protected void type(WebElement element, String text) {
        waitHelper.waitForVisible(element);
        log.debug("Typing '{}' into element", text);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(WebElement element) {
        waitHelper.waitForVisible(element);
        String text = element.getText();
        log.debug("Got text: '{}'", text);
        return text;
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            log.warn("Element not found or stale: {}", e.getMessage());
            return false;
        }
    }

    protected void selectByVisibleText(WebElement dropdown, String text) {
        waitHelper.waitForVisible(dropdown);
        new Select(dropdown).selectByVisibleText(text);
        log.debug("Selected '{}' from dropdown", text);
    }

    protected void selectByValue(WebElement dropdown, String value) {
        waitHelper.waitForVisible(dropdown);
        new Select(dropdown).selectByValue(value);
    }

    protected void scrollToElement(WebElement element) {
        jsHelper.scrollToElement(element);
    }

    protected void clickByJS(WebElement element) {
        jsHelper.clickByJS(element);
    }

    protected String getPageTitle() {
        return driver.getTitle();
    }

    protected String getCurrentURL() {
        return driver.getCurrentUrl();
    }
}
