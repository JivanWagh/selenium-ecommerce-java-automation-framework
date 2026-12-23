
package com.selenium.tests;

import com.selenium.base.BaseTest;
import com.selenium.config.ConfigReader;
import com.selenium.pages.LoginPage;
import com.selenium.pages.InventoryPage;

import io.qameta.allure.*;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Epic("E-commerce")
@Feature("User Authentication")
public class LoginTest extends BaseTest {

    @Test(
            description = "Login with valid credentials",
            groups = {"smoke", "regression"}
    )
    @Story("Successful login")
    @Severity(SeverityLevel.CRITICAL)
    public void validLoginTest() {

        LoginPage loginPage =
                new LoginPage(getDriver());

        Allure.step("Open application", () ->
                loginPage.open(
                        ConfigReader.get("base.url")
                )
        );

        Allure.step("Login using valid credentials", () ->
                loginPage.login(
                        ConfigReader.get("test.username"),
                        ConfigReader.get("test.password")
                )
        );

        InventoryPage inventoryPage =
                new InventoryPage(getDriver());

        Allure.step("Verify inventory page", () ->
                Assert.assertEquals(
                        inventoryPage.getPageTitle(),
                        "Products",
                        "Login was not successful"
                )
        );
    }

    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData() {

        return new Object[][] {

                {
                        "invalid_user",
                        "secret_sauce",
                        "Username and password do not match"
                },

                {
                        "standard_user",
                        "wrong_password",
                        "Username and password do not match"
                },

                {
                        "",
                        "secret_sauce",
                        "Username is required"
                },

                {
                        "standard_user",
                        "",
                        "Password is required"
                }

        };
    }

    @Test(
            description = "Validate invalid login scenarios",
            groups = {"regression"},
            dataProvider = "invalidLoginData"
    )
    @Story("Invalid login")
    @Severity(SeverityLevel.NORMAL)
    public void invalidLoginTest(
            String username,
            String password,
            String expectedMessage) {

        LoginPage loginPage =
                new LoginPage(getDriver());

        loginPage.open(
                ConfigReader.get("base.url")
        );

        loginPage.login(username, password);

        String actualMessage =
                loginPage.getErrorMessage();

        Assert.assertTrue(
                actualMessage.contains(expectedMessage),
                "Unexpected login error: " + actualMessage
        );
    }
}
