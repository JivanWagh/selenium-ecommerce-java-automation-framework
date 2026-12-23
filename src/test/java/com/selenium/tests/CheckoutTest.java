
package com.selenium.tests;

import com.selenium.base.BaseTest;
import com.selenium.config.ConfigReader;

import com.selenium.pages.LoginPage;
import com.selenium.pages.InventoryPage;
import com.selenium.pages.CartPage;
import com.selenium.pages.CheckoutInformationPage;
import com.selenium.pages.CheckoutOverviewPage;
import com.selenium.pages.CheckoutCompletePage;

import com.selenium.testdata.TestData;

import io.qameta.allure.*;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

@Epic("E-commerce")
@Feature("Checkout")
public class CheckoutTest extends BaseTest {

    @Test(
            description = "Complete end-to-end purchase",
            groups = {"smoke", "regression", "e2e"}
    )
    @Story("Successful order placement")
    @Severity(SeverityLevel.BLOCKER)
    @Owner("Automation Team")
    @Description(
            "Verify the complete customer purchase journey"
    )
    public void completePurchaseTest() {

        // STEP 1: Login
        LoginPage loginPage =
                new LoginPage(getDriver());

        Allure.step("Open application and login", () -> {

            loginPage.open(
                    ConfigReader.get("base.url")
            );

            loginPage.login(
                    ConfigReader.get("test.username"),
                    ConfigReader.get("test.password")
            );
        });

        // STEP 2: Add product
        InventoryPage inventoryPage =
                new InventoryPage(getDriver());

        Allure.step("Add Backpack to cart", () -> {

            Assert.assertEquals(
                    inventoryPage.getPageTitle(),
                    "Products"
            );

            inventoryPage.addProductToCart(
                    TestData.BACKPACK
            );

            Assert.assertEquals(
                    inventoryPage.getCartCount(),
                    "1"
            );
        });

        // STEP 3: Verify cart
        CartPage cartPage =
                new CartPage(getDriver());

        Allure.step("Verify shopping cart", () -> {

            inventoryPage.openCart();

            Assert.assertEquals(
                    cartPage.getItemNames(),
                    List.of(TestData.BACKPACK)
            );

            cartPage.proceedToCheckout();
        });

        // STEP 4: Enter customer information
        CheckoutInformationPage informationPage =
                new CheckoutInformationPage(getDriver());

        Allure.step("Enter customer information", () -> {

            informationPage.enterCustomerDetails(
                    TestData.FIRST_NAME,
                    TestData.LAST_NAME,
                    TestData.POSTAL_CODE
            );

            informationPage.continueCheckout();
        });

        // STEP 5: Validate overview
        CheckoutOverviewPage overviewPage =
                new CheckoutOverviewPage(getDriver());

        Allure.step("Verify order overview", () -> {

            Assert.assertEquals(
                    overviewPage.getItemNames(),
                    List.of(TestData.BACKPACK)
            );

            Assert.assertTrue(
                    overviewPage.getTotal()
                            .contains("Total:")
            );
        });

        // STEP 6: Finish order
        CheckoutCompletePage completePage =
                new CheckoutCompletePage(getDriver());

        Allure.step("Finish purchase", () -> {

            overviewPage.finishOrder();

            Assert.assertEquals(
                    completePage.getConfirmationHeader(),
                    TestData.EXPECTED_ORDER_MESSAGE,
                    "Order confirmation was not displayed"
            );

            Assert.assertFalse(
                    completePage.getConfirmationMessage().isBlank(),
                    "Order confirmation message is empty"
            );
        });
    }

    private CheckoutInformationPage openCheckoutPage() {

        LoginPage loginPage = new LoginPage(getDriver());

        loginPage.open(ConfigReader.get("base.url"));

        loginPage.login(
                ConfigReader.get("test.username"),
                ConfigReader.get("test.password")
        );

        InventoryPage inventoryPage =
                new InventoryPage(getDriver());

        inventoryPage.addProductToCart(TestData.BACKPACK);

        inventoryPage.openCart();

        CartPage cartPage = new CartPage(getDriver());

        cartPage.proceedToCheckout();

        return new CheckoutInformationPage(getDriver());
    }

    @DataProvider(name = "checkoutValidationData")
    public Object[][] checkoutValidationData() {

        return new Object[][] {

                {
                        "",
                        "Tester",
                        "400001",
                        "First Name is required"
                },

                {
                        "Automation",
                        "",
                        "400001",
                        "Last Name is required"
                },

                {
                        "Automation",
                        "Tester",
                        "",
                        "Postal Code is required"
                }

        };
    }

    @Test(
            description = "Verify checkout mandatory field validation",
            groups = {"regression"},
            dataProvider = "checkoutValidationData"
    )
    @Story("Checkout form validation")
    public void verifyCheckoutMandatoryFields(
            String firstName,
            String lastName,
            String postalCode,
            String expectedError) {

        CheckoutInformationPage checkoutPage =
                openCheckoutPage();

        checkoutPage.enterCustomerDetails(
                firstName,
                lastName,
                postalCode
        );

        checkoutPage.continueCheckout();

        String actualError =
                checkoutPage.getErrorMessage();

        Assert.assertTrue(
                actualError.contains(expectedError),
                "Unexpected checkout error: " + actualError
        );
    }

    @Test(
            description = "Verify valid checkout information is accepted",
            groups = {"regression"}
    )
    @Story("Checkout information validation")
    public void validCheckoutInformationTest() {

        CheckoutInformationPage checkoutPage =
                openCheckoutPage();

        checkoutPage.enterCustomerDetails(
                TestData.FIRST_NAME,
                TestData.LAST_NAME,
                TestData.POSTAL_CODE
        );

        checkoutPage.continueCheckout();

        CheckoutOverviewPage overviewPage =
                new CheckoutOverviewPage(getDriver());

        Assert.assertTrue(
                overviewPage.getItemNames()
                        .contains(TestData.BACKPACK),
                "Checkout overview did not contain the selected product"
        );
    }

}
