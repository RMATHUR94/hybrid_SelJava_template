package com.framework.pages;

import com.framework.base.BasePage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * InventoryPage — Page Object for the Products/Inventory screen.
 * Reached after successful login on saucedemo.com
 */
public class InventoryPage extends BasePage {

    private static final Logger log = LogManager.getLogger(InventoryPage.class);

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(css = ".inventory_item")
    private List<WebElement> productItems;

    @FindBy(css = ".shopping_cart_link")
    private WebElement cartIcon;

    @FindBy(css = ".product_sort_container")
    private WebElement sortDropdown;

    @FindBy(id = "react-burger-menu-btn")
    private WebElement menuButton;

    @FindBy(id = "logout_sidebar_link")
    private WebElement logoutLink;

    public InventoryPage(WebDriver driver) {
        super(driver);
        log.info("InventoryPage initialized");
    }

    public boolean isLoaded() {
        boolean loaded = getCurrentURL().contains("inventory");
        log.info("InventoryPage loaded: {}", loaded);
        return loaded;
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    public int getProductCount() {
        return productItems.size();
    }

    public void sortBy(String option) {
        log.info("Sorting products by: {}", option);
        selectByVisibleText(sortDropdown, option);
    }

    public void addFirstProductToCart() {
        log.info("Adding first product to cart");
        WebElement addBtn = productItems.get(0)
                .findElement(org.openqa.selenium.By.cssSelector(".btn_primary"));
        click(addBtn);
    }

    public String getFirstProductName() {
        return getText(productItems.get(0)
                .findElement(org.openqa.selenium.By.cssSelector(".inventory_item_name")));
    }

    public LoginPage logout() {
        log.info("Logging out");
        click(menuButton);
        waitHelper.waitForVisible(logoutLink);
        click(logoutLink);
        return new LoginPage(driver);
    }
}
