package io.github.logeshlodi.extentreports.pages;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.extentreports.logs.JsErrorLogUtils;
import io.github.logeshlodi.extentreports.logs.LogUtils;
import io.github.logeshlodi.extentreports.practice.PracticeSiteServer;

/**
 * Fluent page object for a page whose own script fails: the-internet's "JavaScript onload error"
 * page (https://the-internet.herokuapp.com/javascript_error). A failing script is a bug the page
 * does not show, so the test reads the browser console.
 *
 * <p>Dec 2026: this check used to be part of the nopCommerce admin login (an invalid email wrote an
 * error to the console). That site blocks automated browsers and Sauce Demo, which replaced it,
 * writes no such error, so the check moved to this page, which exists for exactly this lesson.
 */
public class JavaScriptErrorPage extends BasePage {

    public static final String EXPECTED_ERROR = "Cannot read properties of undefined (reading 'xyz')";

    public JavaScriptErrorPage(WebDriver driver) {
        super(driver);
    }

    public JavaScriptErrorPage open() {
        LogUtils.info("Opening a page whose script fails on load.");
        driver.get(PracticeSiteServer.page("jserror.url", "the-internet/javascript_error.html"));
        return this;
    }

    /** Checks the browser console for the page's JavaScript error (Chrome only). */
    public JavaScriptErrorPage verifyConsoleError() {
        if (!JsErrorLogUtils.isSupported(driver)) {
            LogUtils.info("Browser console logs are only readable in Chrome; check skipped.");
            return this;
        }
        LogUtils.info("Verifying the JavaScript console error.");
        assertThat(JsErrorLogUtils.hasError(driver, EXPECTED_ERROR)).as("console error logged").isTrue();
        return this;
    }
}
