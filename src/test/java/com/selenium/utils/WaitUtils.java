
package com.selenium.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public final class WaitUtils {

    private final WebDriverWait wait;

    public WaitUtils(
            WebDriver driver,
            Duration timeout) {

        Objects.requireNonNull(driver);
        Objects.requireNonNull(timeout);

        if (timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException(
                    "Timeout must be positive"
            );
        }

        this.wait = new WebDriverWait(driver, timeout);
    }

    public WebElement visible(By locator) {

        Objects.requireNonNull(locator);

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        locator
                )
        );
    }

    public WebElement clickable(By locator) {

        Objects.requireNonNull(locator);

        return wait.until(
                ExpectedConditions.elementToBeClickable(
                        locator
                )
        );
    }

    public List<WebElement> allVisible(By locator) {

        Objects.requireNonNull(locator);

        return wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        locator
                )
        );
    }

    public String text(By locator) {

        return visible(locator)
                .getText()
                .trim();
    }

    public void click(By locator) {

        clickable(locator).click();
    }

    // Overloaded method for component WebElements
    public void click(WebElement element) {

        Objects.requireNonNull(element);

        wait.until(
                ExpectedConditions.elementToBeClickable(element)
        ).click();
    }

    public void type(By locator, String value) {

        Objects.requireNonNull(value);

        WebElement element = clickable(locator);

        element.clear();
        element.sendKeys(value);
    }

    public <T> T until(Function<WebDriver, T> condition) {

        Objects.requireNonNull(condition);

        return wait.until(condition);
    }
}
