package com.selenium.pages;

import com.selenium.base.BasePage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CheckoutOverviewPage extends BasePage {

    private final By items =
            By.cssSelector(".cart_item");

    private final By itemName =
            By.cssSelector(".inventory_item_name");

    private final By total =
            By.cssSelector(".summary_total_label");

    private final By finishButton =
            By.id("finish");

    public CheckoutOverviewPage(WebDriver driver) {

        super(driver);
    }

    public List<String> getItemNames() {

        return waits.allVisible(items)
                .stream()
                .map(item ->
                        item.findElement(itemName)
                                .getText()
                                .trim()
                )
                .toList();
    }

    public String getTotal() {

        return text(total);
    }

    public void finishOrder() {

        click(finishButton);
    }
}