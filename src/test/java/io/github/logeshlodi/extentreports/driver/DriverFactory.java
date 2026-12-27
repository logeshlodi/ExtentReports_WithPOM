package io.github.logeshlodi.extentreports.driver;

import java.net.URI;
import java.net.MalformedURLException;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

import io.github.logeshlodi.extentreports.config.Config;
import io.github.logeshlodi.extentreports.logs.LogUtils;

/**
 * Creates and holds one WebDriver per thread.
 *
 * <p>Why a ThreadLocal: TestNG can run methods in parallel. A shared static driver would let
 * two tests drive the same browser; a ThreadLocal gives each thread its own.
 * Why no WebDriverManager or System.setProperty("webdriver.chrome.driver"): since Selenium 4.6,
 * Selenium Manager finds or downloads the right driver by itself.
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    /** Starts a browser for the current thread, using browser, headless and grid.url from Config. */
    public static WebDriver start() {
        String browser = Config.get("browser", "chrome").toLowerCase(Locale.ROOT);
        boolean headless = Config.getBoolean("headless", false);
        String gridUrl = Config.get("grid.url");

        Capabilities options = options(browser, headless);
        WebDriver driver = gridUrl.isEmpty() ? local(browser, options) : remote(gridUrl, options);
        // Explicit waits do the waiting; a zero implicit wait keeps them predictable.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        if (!headless) {
            driver.manage().window().maximize();
        }
        LogUtils.info("Started " + browser + (headless ? " (headless)" : "") + (gridUrl.isEmpty() ? "" : " on " + gridUrl));
        DRIVER.set(driver);
        return driver;
    }

    /** The current thread's browser, or null when none is running. */
    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }

    public static String browserName() {
        return Config.get("browser", "chrome").toLowerCase(Locale.ROOT);
    }

    private static Capabilities options(String browser, boolean headless) {
        return switch (browser) {
            case "chrome" -> {
                ChromeOptions browserOptions = new ChromeOptions();
                if (headless) {
                    browserOptions.addArguments("--headless=new", "--window-size=1920,1080");
                }
                // Dec 2026: Chrome's password manager checks a typed password against known
                // leaks and, for a public demo password such as Sauce Demo's, opens a "Change
                // your password" dialog over the page that swallows the next clicks. Tests use
                // throwaway demo logins, so the password manager is turned off.
                browserOptions.setExperimentalOption("prefs", Map.of(
                        "credentials_enable_service", false,
                        "profile.password_manager_enabled", false,
                        "profile.password_manager_leak_detection", false));
                // Lets logs.JsErrorLogUtils read the browser console (Chrome only).
                LoggingPreferences browserLogging = new LoggingPreferences();
                browserLogging.enable(LogType.BROWSER, Level.ALL);
                browserOptions.setCapability("goog:loggingPrefs", browserLogging);
                yield browserOptions;
            }
            case "firefox" -> {
                FirefoxOptions browserOptions = new FirefoxOptions();
                if (headless) {
                    browserOptions.addArguments("-headless", "-width=1920", "-height=1080");
                }
                yield browserOptions;
            }
            case "edge" -> {
                EdgeOptions browserOptions = new EdgeOptions();
                if (headless) {
                    browserOptions.addArguments("--headless=new", "--window-size=1920,1080");
                }
                yield browserOptions;
            }
            case "safari" -> new SafariOptions();
            default -> throw new IllegalArgumentException(
                    "Unknown browser '" + browser + "'. Use chrome, firefox, edge or safari.");
        };
    }

    private static WebDriver local(String browser, Capabilities options) {
        return switch (browser) {
            case "chrome" -> new ChromeDriver((ChromeOptions) options);
            case "firefox" -> new FirefoxDriver((FirefoxOptions) options);
            case "edge" -> new EdgeDriver((EdgeOptions) options);
            case "safari" -> new SafariDriver((SafariOptions) options);
            default -> throw new IllegalArgumentException(browser);
        };
    }

    private static WebDriver remote(String gridUrl, Capabilities options) {
        try {
            return new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("grid.url is not a valid URL: " + gridUrl, e);
        }
    }
}
