package com.selenium.listeners;

import com.selenium.driver.DriverFactory;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/** Logs test lifecycle events and saves a screenshot when a UI test fails. */
public class TestListener implements ITestListener {
    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS")
                    .withZone(ZoneOffset.UTC);

    private static final Logger log =
            LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        log.info("TEST STARTED: {}", result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("TEST PASSED: {}", result.getName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("TEST SKIPPED: {}", result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error(
                "TEST FAILED: {}",
                result.getName(),
                result.getThrowable()
        );

        WebDriver driver = DriverFactory.getDriverOrNull();
        if (driver == null) {
            log.warn("Browser unavailable; screenshot not captured");
            return;
        }

        try {

            // Capture screenshot bytes
            byte[] screenshot =
                    ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

            // Attach screenshot to Allure
            Allure.attachment(
                    "Failure Screenshot",
                    new ByteArrayInputStream(screenshot)
            );

            // Save a separate screenshot file
            Path directory = Path.of("target", "screenshots");
            Files.createDirectories(directory);

            String safeName = result.getMethod().getQualifiedName()
                    .replaceAll("[^A-Za-z0-9._-]", "_");
            String fileName = safeName + "-"
                    + TIMESTAMP.format(Instant.now())
                    + "-"
                    + UUID.randomUUID()
                    + ".png";
            Path screenshotPath = directory.resolve(fileName);

            Files.write(screenshotPath, screenshot);

            log.info(
                    "Screenshot saved: {}",
                    screenshotPath
            );

        } catch (Exception exception) {
            // Do not hide the original test failure
            log.error(
                    "Unable to capture failure screenshot",
                    exception
            );
        }
    }
}
