package com.selenium.base;

import com.selenium.config.ConfigReader;
import com.selenium.utils.WaitUtils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;
import java.util.Objects;

public abstract class BasePage {

    protected final WebDriver driver;

    protected final WaitUtils waits;

    protected BasePage(WebDriver driver) {

        this.driver = Objects.requireNonNull(driver);

        this.waits = new WaitUtils(
                driver,
                Duration.ofSeconds(
                        ConfigReader.getInt("timeout.seconds")
                )
        );
    }

    protected void click(By locator) {

        waits.click(locator);
    }

    protected void type(By locator, String value) {

        waits.type(locator, value);
    }

    protected String text(By locator) {

        return waits.text(locator);
    }

    protected boolean isVisible(By locator) {

        return waits.visible(locator).isDisplayed();
    }
}