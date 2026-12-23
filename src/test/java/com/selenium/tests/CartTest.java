
package com.selenium.tests;

import com.selenium.base.BaseTest;
import com.selenium.config.ConfigReader;
import com.selenium.pages.LoginPage;
import com.selenium.pages.InventoryPage;
import com.selenium.pages.CartPage;
import com.selenium.testdata.TestData;

import io.qameta.allure.*;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Set;

@Epic("E-commerce")
@Feature("Shopping Cart")
public class CartTest extends BaseTest {

    private InventoryPage inventoryPage;

    private CartPage cartPage;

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
            description = "Add one product to cart",
            groups = {"smoke", "regression"}
    )
    @Story("Add product")
    public void addProductToCartTest() {

        inventoryPage.addProductToCart(
                TestData.BACKPACK
        );

        Assert.assertEquals(
                inventoryPage.getCartCount(),
                "1"
        );

        inventoryPage.openCart();

        cartPage = new CartPage(getDriver());

        Assert.assertEquals(
                cartPage.getItemNames(),
                List.of(TestData.BACKPACK)
        );
    }

    @Test(
            description = "Add multiple products and verify cart",
            groups = {"regression"}
    )
    @Story("Multiple products in cart")
    public void addMultipleProductsTest() {

        inventoryPage.addProductToCart(
                TestData.BACKPACK
        );

        inventoryPage.addProductToCart(
                TestData.BIKE_LIGHT
        );

        Assert.assertEquals(
                inventoryPage.getCartCount(),
                "2"
        );

        inventoryPage.openCart();

        cartPage = new CartPage(getDriver());

        Set<String> actualItems =
                Set.copyOf(cartPage.getItemNames());

        Assert.assertEquals(
                actualItems,
                Set.of(
                        TestData.BACKPACK,
                        TestData.BIKE_LIGHT
                )
        );
    }

    @Test(
            description = "Remove product from cart",
            groups = {"regression"}
    )
    @Story("Remove product")
    public void removeProductFromCartTest() {

        inventoryPage.addProductToCart(
                TestData.BACKPACK
        );

        inventoryPage.addProductToCart(
                TestData.BIKE_LIGHT
        );

        inventoryPage.openCart();

        cartPage = new CartPage(getDriver());

        cartPage.removeProduct(
                TestData.BACKPACK
        );

        List<String> remainingItems =
                cartPage.getItemNames();

        Assert.assertEquals(
                remainingItems,
                List.of(TestData.BIKE_LIGHT)
        );
    }
}
