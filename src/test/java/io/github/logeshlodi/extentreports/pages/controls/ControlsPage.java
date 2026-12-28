package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;

import io.github.logeshlodi.extentreports.logs.LogUtils;
import io.github.logeshlodi.extentreports.pages.BasePage;
import io.github.logeshlodi.extentreports.practice.PracticeSiteServer;
import io.github.logeshlodi.extentreports.reports.ExtentTestManager;

/**
 * Parent of the "every common control" page objects. Adds two ways to report what the page object
 * does, on top of {@link BasePage}'s waiting helpers:
 * <ul>
 *   <li>{@link #step(String)}: an action, written to the log and as an INFO line in the test's
 *       Extent entry;</li>
 *   <li>{@link #checked(String)}: a result worth seeing, written the same way with a screenshot of
 *       the page at that moment (Base64, so the HTML report has no loose image files).</li>
 * </ul>
 * Outside a test (no Extent entry), or while a browser dialog blocks screenshots, only the text is
 * written. The listener still adds a screenshot to every failure.
 *
 * <p>Dec 2026 (coverage round): new.
 */
public abstract class ControlsPage extends BasePage {

    protected ControlsPage(WebDriver driver) {
        super(driver);
    }

    /** Opens the live page from config.properties ({@code liveUrlKey}), or its local copy with {@code site=local}. */
    protected void openPage(String liveUrlKey, String localPath) {
        String url = PracticeSiteServer.page(liveUrlKey, localPath);
        step("Open " + url);
        driver.get(url);
    }

    protected void step(String message) {
        LogUtils.info(message);
        ExtentTest test = ExtentTestManager.getTest();
        if (test != null) {
            test.info(message);
        }
    }

    protected void checked(String message) {
        LogUtils.info(message);
        ExtentTest test = ExtentTestManager.getTest();
        if (test == null) {
            return;
        }
        try {
            String screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
            test.pass(message, MediaEntityBuilder.createScreenCaptureFromBase64String(screenshot).build());
        } catch (RuntimeException e) {
            test.pass(message);
        }
    }
}
