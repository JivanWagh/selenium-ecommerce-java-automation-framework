
package com.selenium.tests;

import com.selenium.base.BaseTest;
import com.selenium.config.ConfigReader;
import com.selenium.pages.LoginPage;
import com.selenium.pages.InventoryPage;
import com.selenium.components.ProductCard;

import io.qameta.allure.*;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

@Epic("E-commerce")
@Feature("Product Inventory")
public class InventoryTest extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod(alwaysRun = true)
    public void loginToApplication() {

        LoginPage loginPage =
                new LoginPage(getDriver());

        loginPage.open(
                ConfigReader.get("base.url")
        );

        loginPage.login(
                ConfigReader.get("test.username"),
                ConfigReader.get("test.password")
        );

        inventoryPage =
                new InventoryPage(getDriver());
    }

    @Test(
            description = "Verify products displayed",
            groups = {"smoke", "regression"}
    )
    @Story("View inventory")
    public void verifyProductsDisplayed() {

        Assert.assertEquals(
                inventoryPage.getPageTitle(),
                "Products"
        );

        List<ProductCard> products =
                inventoryPage.getProducts();

        Assert.assertTrue(
                products.size() > 0,
                "No products are displayed"
        );
    }

    @Test(
            description = "Verify product sorting by price",
            groups = {"regression"}
    )
    @Story("Sort products")
    public void verifyPriceSorting() {

        inventoryPage.sortProductsByPriceLowToHigh();

        List<BigDecimal> actualPrices =
                inventoryPage.getProductPrices();

        List<BigDecimal> expectedPrices =
                actualPrices.stream()
                        .sorted()
                        .toList();

        Assert.assertEquals(
                actualPrices,
                expectedPrices,
                "Products are not sorted by price"
        );
    }
}
