
package com.selenium.pages;

import com.selenium.base.BasePage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.NoSuchElementException;

import java.util.List;

public class CartPage extends BasePage {

    private final By cartItems =
            By.cssSelector(".cart_item");

    private final By itemName =
            By.cssSelector(".inventory_item_name");

    private final By checkoutButton =
            By.cssSelector("[data-test='checkout']");

    public CartPage(WebDriver driver) {

        super(driver);
    }

    public List<String> getItemNames() {

        return waits.allVisible(cartItems)
                .stream()
                .map(item ->
                        item.findElement(itemName)
                                .getText()
                                .trim()
                )
                .toList();
    }

    public void removeProduct(String productName) {

        for (WebElement item : waits.allVisible(cartItems)) {

            String name = item.findElement(itemName)
                    .getText()
                    .trim();

            if (name.equals(productName)) {

                WebElement removeButton =
                        item.findElement(
                                By.cssSelector("button.cart_button")
                        );

                waits.click(removeButton);

                return;
            }
        }

        throw new NoSuchElementException(
                "Cart product not found: " + productName
        );
    }

    public void proceedToCheckout() {

        click(checkoutButton);
    }
}
