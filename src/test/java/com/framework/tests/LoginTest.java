package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.listeners.RetryAnalyzer;
import com.framework.listeners.TestListener;
import com.framework.pages.InventoryPage;
import com.framework.pages.LoginPage;
import com.framework.utils.ConfigReader;
import com.framework.utils.ExcelReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * LoginTest — all test scenarios for the Login feature.
 *
 * Demonstrates:
 * - Smoke test       (@Test + groups = "smoke")
 * - Data-driven test (@Test + @DataProvider from Excel)
 * - Negative test    (invalid credentials)
 * - Retry logic      (retryAnalyzer)
 *
 * Test site: https://www.saucedemo.com
 */
@Listeners(TestListener.class)
public class LoginTest extends BaseTest {

    private static final Logger log = LogManager.getLogger(LoginTest.class);

    // ─────────────────────────────────────────
    //  SMOKE TESTS
    // ─────────────────────────────────────────

    /**
     * TC001 — Valid login navigates to Inventory page.
     * Group: smoke, regression
     */
    @Test(
        priority    = 1,
        groups      = {"smoke", "regression"},
        description = "Valid credentials should navigate to Products page"
    )
    public void tc001_validLogin() {
        TestListener.logInfo("TC001: Testing valid login");

        String username = ConfigReader.get("valid.username");
        String password = ConfigReader.get("valid.password");

        LoginPage loginPage     = new LoginPage(getDriver());
        InventoryPage inventory = loginPage.login(username, password);

        Assert.assertTrue(inventory.isLoaded(),
                "Inventory page not loaded after valid login");
        Assert.assertEquals(inventory.getPageTitle(), "Products",
                "Page title mismatch");

        TestListener.logInfo("TC001 PASSED — Products page loaded");
        log.info("TC001 PASSED");
    }

    /**
     * TC002 — Invalid credentials show error message.
     * Group: smoke, regression
     */
    @Test(
        priority    = 2,
        groups      = {"smoke", "regression"},
        description = "Invalid credentials should show error message",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void tc002_invalidLogin() {
        TestListener.logInfo("TC002: Testing invalid credentials");

        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.enterUsername(ConfigReader.get("invalid.username"));
        loginPage.enterPassword(ConfigReader.get("invalid.password"));
        loginPage.clickLoginButton();

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message not shown for invalid login");
        Assert.assertTrue(loginPage.getErrorMessage().toLowerCase().contains("username"),
                "Error message text mismatch");

        log.info("TC002 PASSED");
    }

    /**
     * TC003 — Empty fields show error.
     * Group: regression
     */
    @Test(
        priority    = 3,
        groups      = {"regression"},
        description = "Empty username/password fields should show validation error"
    )
    public void tc003_emptyFields() {
        TestListener.logInfo("TC003: Testing empty field submission");

        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.enterUsername("");
        loginPage.enterPassword("");
        loginPage.clickLoginButton();

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message not shown for empty fields");

        log.info("TC003 PASSED");
    }

    // ─────────────────────────────────────────
    //  DATA-DRIVEN TESTS
    // ─────────────────────────────────────────

    /**
     * TC004 — Data-driven login from Excel.
     *
     * Excel: testdata/LoginData.xlsx | Sheet: Login
     * Columns: username | password | expectedResult (pass/fail)
     */
    @Test(
        priority     = 4,
        groups       = {"regression"},
        dataProvider = "loginDataProvider",
        description  = "Data-driven login test from Excel"
    )
    public void tc004_dataDriverLogin(String username, String password, String expected) {
        TestListener.logInfo("TC004: username=" + username + " | expected=" + expected);

        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login(username, password);

        if ("pass".equalsIgnoreCase(expected)) {
            InventoryPage inventory = new InventoryPage(getDriver());
            Assert.assertTrue(inventory.isLoaded(),
                    "Expected successful login for user: " + username);
        } else {
            Assert.assertTrue(loginPage.isErrorDisplayed(),
                    "Expected error for user: " + username);
        }

        log.info("TC004 row PASSED — user: {}", username);
    }

    /**
     * @DataProvider reads test data from Excel.
     * Each row in Excel = one test method execution.
     *
     * NOTE: If LoginData.xlsx doesn't exist, this test is skipped.
     * Create the file per README instructions.
     */
    @DataProvider(name = "loginDataProvider", parallel = false)
    public Object[][] loginData() {
        try {
            return ExcelReader.getData("LoginData.xlsx", "Login");
        } catch (Exception e) {
            log.warn("LoginData.xlsx not found — skipping data-driven test: {}", e.getMessage());
            // Return minimal fallback data so test doesn't crash suite
            return new Object[][] {
                { ConfigReader.get("valid.username"),   ConfigReader.get("valid.password"),   "pass" },
                { ConfigReader.get("invalid.username"), ConfigReader.get("invalid.password"), "fail" }
            };
        }
    }
}
