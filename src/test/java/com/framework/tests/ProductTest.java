package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.listeners.TestListener;
import com.framework.pages.InventoryPage;
import com.framework.pages.LoginPage;
import com.framework.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * ProductTest — tests for the Inventory/Products page.
 *
 * Demonstrates:
 * - @BeforeMethod for common pre-conditions (login before each test)
 * - Chained Page Object usage (Login → Inventory)
 * - Regression group tests
 */
@Listeners(TestListener.class)
public class ProductTest extends BaseTest {

    private static final Logger log   = LogManager.getLogger(ProductTest.class);
    private InventoryPage inventoryPage;

    /**
     * Login before every test in this class.
     * @BeforeMethod runs AFTER BaseTest.setUp() (which opens the browser).
     */
    @BeforeMethod(alwaysRun = true)
    public void loginBeforeTest() {
        log.info("ProductTest @BeforeMethod — logging in");
        LoginPage loginPage = new LoginPage(getDriver());
        inventoryPage = loginPage.login(
                ConfigReader.get("valid.username"),
                ConfigReader.get("valid.password")
        );
    }

    // ─────────────────────────────────────────
    //  Tests
    // ─────────────────────────────────────────

    @Test(
        priority    = 1,
        groups      = {"regression"},
        description = "Inventory page should display 6 products"
    )
    public void tc005_productCountOnInventoryPage() {
        TestListener.logInfo("TC005: Verifying product count");

        int count = inventoryPage.getProductCount();
        log.info("Product count found: {}", count);

        Assert.assertEquals(count, 6, "Expected 6 products on inventory page");
        log.info("TC005 PASSED — Product count: {}", count);
    }

    @Test(
        priority    = 2,
        groups      = {"regression"},
        description = "Products page title should be 'Products'"
    )
    public void tc006_verifyPageTitle() {
        TestListener.logInfo("TC006: Verifying page title");

        String title = inventoryPage.getPageTitle();
        log.info("Page title found: '{}'", title);

        Assert.assertEquals(title, "Products", "Page title mismatch");
        log.info("TC006 PASSED");
    }

    @Test(
        priority    = 3,
        groups      = {"regression"},
        description = "Logout from inventory page should redirect to login"
    )
    public void tc007_logoutFromInventory() {
        TestListener.logInfo("TC007: Testing logout");

        LoginPage loginPage = inventoryPage.logout();

        Assert.assertTrue(loginPage.isOnLoginPage(),
                "Not on login page after logout");
        log.info("TC007 PASSED — Successfully logged out");
    }
}
