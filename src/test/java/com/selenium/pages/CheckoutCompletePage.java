package com.selenium.pages;

import com.selenium.base.BasePage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutCompletePage extends BasePage {

    private final By confirmationHeader =
            By.cssSelector(".complete-header");

    private final By confirmationMessage =
            By.cssSelector(".complete-text");

    private final By backHomeButton =
            By.id("back-to-products");

    public CheckoutCompletePage(WebDriver driver) {

        super(driver);
    }

    public String getConfirmationHeader() {

        return text(confirmationHeader);
    }

    public String getConfirmationMessage() {

        return text(confirmationMessage);
    }

    public void returnToProducts() {

        click(backHomeButton);
    }
}