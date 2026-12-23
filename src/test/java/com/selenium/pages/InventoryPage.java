
package com.selenium.pages;

import com.selenium.base.BasePage;
import com.selenium.components.ProductCard;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Comparator;

public class InventoryPage extends BasePage {

    private final By pageTitle =
            By.cssSelector(".title");

    private final By productCards =
            By.cssSelector(".inventory_item");

    private final By sortDropdown =
            By.cssSelector("[data-test='product-sort-container']");

    private final By cartLink =
            By.cssSelector(".shopping_cart_link");

    private final By cartBadge =
            By.cssSelector(".shopping_cart_badge");

    public InventoryPage(WebDriver driver) {

        super(driver);
    }

    public String getPageTitle() {

        return text(pageTitle);
    }

    public List<ProductCard> getProducts() {

        List<WebElement> elements =
                waits.allVisible(productCards);

        return elements.stream()
                .map(element ->
                        new ProductCard(element, waits)
                )
                .toList();
    }

    public ProductCard getProduct(String productName) {

        return getProducts()
                .stream()
                .filter(product ->
                        product.getName().equals(productName)
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product not found: " + productName
                        )
                );
    }

    public void addProductToCart(String productName) {

        getProduct(productName).addToCart();
    }

    public void removeProductFromCart(String productName) {

        getProduct(productName).removeFromCart();
    }

    public List<BigDecimal> getProductPrices() {

        return getProducts()
                .stream()
                .map(ProductCard::getPrice)
                .toList();
    }

    public void sortProductsByPriceLowToHigh() {

        Select sort = new Select(
                waits.visible(sortDropdown)
        );

        sort.selectByValue("lohi");

        waits.until(driver -> {

            List<BigDecimal> prices = getProductPrices();

            List<BigDecimal> sortedPrices =
                    prices.stream()
                            .sorted()
                            .toList();

            return prices.equals(sortedPrices);
        });
    }

    public void openCart() {

        click(cartLink);
    }

    public String getCartCount() {

        return text(cartBadge);
    }
}
