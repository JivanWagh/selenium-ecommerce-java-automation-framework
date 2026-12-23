package com.selenium.base;

import com.selenium.driver.DriverFactory;

import org.openqa.selenium.WebDriver;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void setUp() {

        DriverFactory.startDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        DriverFactory.quitDriver();
    }

    protected WebDriver getDriver() {

        return DriverFactory.getDriver();
    }
}