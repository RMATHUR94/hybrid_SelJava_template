package com.framework.pages;

import com.framework.base.BasePage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * LoginPage — Page Object for the Login screen.
 *
 * Demo site: https://www.saucedemo.com
 *
 * Rules of Page Object Model:
 * 1. Each page = one class
 * 2. Locators are private fields annotated with @FindBy
 * 3. Actions are public methods
 * 4. Methods that navigate away return the NEXT page object
 * 5. No assertions here — assertions belong in test classes
 */
public class LoginPage extends BasePage {

    private static final Logger log = LogManager.getLogger(LoginPage.class);

    // ─────────────────────────────────────────
    //  Locators (@FindBy via PageFactory)
    // ─────────────────────────────────────────

    @FindBy(id = "user-name")
    private WebElement usernameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    // ─────────────────────────────────────────
    //  Constructor
    // ─────────────────────────────────────────

    public LoginPage(WebDriver driver) {
        super(driver); // BasePage initializes PageFactory
        log.info("LoginPage initialized");
    }

    // ─────────────────────────────────────────
    //  Action Methods
    // ─────────────────────────────────────────

    public void enterUsername(String username) {
        log.info("Entering username: {}", username);
        type(usernameField, username);
    }

    public void enterPassword(String password) {
        log.info("Entering password");
        type(passwordField, password);
    }

    public InventoryPage clickLoginButton() {
        log.info("Clicking login button");
        click(loginButton);
        return new InventoryPage(driver);
    }

    /**
     * Convenience method — performs full login in one call.
     * Returns InventoryPage (next page after successful login).
     */
    public InventoryPage login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        return clickLoginButton();
    }

    /**
     * Returns error message text.
     * Used to verify failed login attempts.
     */
    public String getErrorMessage() {
        log.info("Retrieving error message");
        return getText(errorMessage);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }

    public boolean isOnLoginPage() {
        return getCurrentURL().contains("saucedemo.com");
    }
}
