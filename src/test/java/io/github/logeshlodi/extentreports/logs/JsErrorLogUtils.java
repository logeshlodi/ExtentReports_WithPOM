package io.github.logeshlodi.extentreports.logs;

import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogType;

/**
 * Reads the browser console through WebDriver's logging API.
 *
 * <p>Works with Chrome (and Chrome on a Grid) when the {@code goog:loggingPrefs} capability is
 * set, which driver.DriverFactory does. Firefox and Safari do not support this legacy API;
 * Selenium's WebDriver BiDi log listeners are the cross-browser replacement.
 */
public final class JsErrorLogUtils {

    private JsErrorLogUtils() {
    }

    public static boolean isSupported(WebDriver driver) {
        return driver instanceof HasCapabilities capableDriver
                && "chrome".equalsIgnoreCase(capableDriver.getCapabilities().getBrowserName());
    }

    public static LogEntries getLogs(WebDriver driver) {
        return driver.manage().logs().get(LogType.BROWSER);
    }

    /** True when the console has an entry containing {@code expectedText}. Reading the log empties it. */
    public static boolean hasError(WebDriver driver, String expectedText) {
        return getLogs(driver).getAll().stream()
                .peek(entry -> LogUtils.info("Console: " + entry.getLevel() + " " + entry.getMessage()))
                .anyMatch(entry -> entry.getMessage().contains(expectedText));
    }
}
