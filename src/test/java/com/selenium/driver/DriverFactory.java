package com.selenium.driver;

import com.selenium.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Locale;

/**
 *  Interview Question:
 *      Why do we use ThreadLocal WebDriver in Selenium?
 *
 *      ThreadLocal maintains a separate WebDriver reference for each execution
 *      thread. This prevents different parallel TestNG tests from
 *      unintentionally sharing the same browser reference and
 *      helps create thread-isolated browser sessions.
 *
 *      Remember, ThreadLocal alone does not isolate test data or
 *      application state.
 *      Those must also be handled separately.
 */

/** Owns one WebDriver session per TestNG execution thread. */
public final class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final Logger log =
            LogManager.getLogger(DriverFactory.class);

    private DriverFactory() { }

    public static void startDriver() {
        if (DRIVER.get() != null) {
            throw new IllegalStateException(
                    "A WebDriver session is already active on this thread");
        }

        String browser = ConfigReader.get("browser").toLowerCase(Locale.ROOT);
        boolean headless = ConfigReader.getBoolean("headless");
        WebDriver driver = createDriver(browser, headless);

        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            driver.manage().timeouts().pageLoadTimeout(
                    Duration.ofSeconds(ConfigReader.getInt("page.load.timeout.seconds")));
            driver.manage().timeouts().scriptTimeout(
                    Duration.ofSeconds(ConfigReader.getInt("script.timeout.seconds")));

            if (!headless) {
                driver.manage().window().maximize();
            }

            DRIVER.set(driver);
        } catch (RuntimeException exception) {
            try {
                driver.quit();
            } catch (RuntimeException quitException) {
                exception.addSuppressed(quitException);
            }
            throw exception;
        }
    }

    private static WebDriver createDriver(String browser, boolean headless) {
        String mode = ConfigReader.get("execution.mode");
        if ("remote".equalsIgnoreCase(mode)) {
            try {
                log.info("Inside RemoteWebDriver");
                return createRemoteDriver(browser, headless);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return switch (browser) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--disable-notifications");
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1440,1000");
                }
                log.info("Inside ChromeDriver");
                yield new ChromeDriver(options);
            }
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                log.info("Inside FirefoxDriver");
                yield new FirefoxDriver(options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                options.addArguments("--disable-notifications");
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1440,1000");
                }
                log.info("Inside EdgeDriver");
                yield new EdgeDriver(options);
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + browser
                            + "'. Supported values: chrome, firefox, edge");
        };
    }

    private static WebDriver createRemoteDriver(String browser, boolean headless) throws Exception {

        URL gridUrl = URI.create(ConfigReader.get("grid.url")).toURL();

        return switch (browser.toLowerCase()) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                yield new RemoteWebDriver(gridUrl, options);
            }
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                yield new RemoteWebDriver(gridUrl, options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                yield new RemoteWebDriver(gridUrl, options);
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + browser);
        };
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver has not been started on this thread");
        }
        return driver;
    }

    public static WebDriver getDriverOrNull() {
        return DRIVER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            DRIVER.remove();
        }
    }
}
