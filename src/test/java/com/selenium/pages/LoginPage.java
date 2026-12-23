
package com.selenium.pages;

import com.selenium.base.BasePage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By usernameInput =
            By.id("user-name");

    private final By passwordInput =
            By.id("password");

    private final By loginButton =
            By.id("login-button");

    private final By errorMessage =
            By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {

        super(driver);
    }

    public void open(String baseUrl) {

        driver.get(baseUrl);

        waits.visible(usernameInput);
    }

    public void login(
            String username,
            String password) {

        type(usernameInput, username);

        type(passwordInput, password);

        click(loginButton);
    }

    public String getErrorMessage() {

        return text(errorMessage);
    }
}
