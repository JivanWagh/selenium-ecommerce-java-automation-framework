
package com.selenium.components;

import com.selenium.utils.WaitUtils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.Objects;

public final class ProductCard {

    private static final By NAME =
            By.cssSelector(".inventory_item_name");

    private static final By PRICE =
            By.cssSelector(".inventory_item_price");

    private static final By CART_BUTTON =
            By.cssSelector("button.btn_inventory");

    private final WebElement root;

    private final WaitUtils waits;

    public ProductCard(
            WebElement root,
            WaitUtils waits) {

        this.root = Objects.requireNonNull(root);

        this.waits = Objects.requireNonNull(waits);
    }

    public String getName() {

        return root.findElement(NAME)
                .getText()
                .trim();
    }

    public BigDecimal getPrice() {

        String price = root.findElement(PRICE)
                .getText()
                .replace("$", "")
                .trim();

        return new BigDecimal(price);
    }

    public void addToCart() {

        waits.click(
                root.findElement(CART_BUTTON)
        );
    }

    public void removeFromCart() {

        waits.click(
                root.findElement(CART_BUTTON)
        );
    }
}
