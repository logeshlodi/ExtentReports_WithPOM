package io.github.logeshlodi.extentreports.pages.controls;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Browser features on the-internet's home page: cookies (through {@code driver.manage()}), local
 * and session storage (through JavaScript), and screenshots taken on purpose: of the window, of one
 * element, and as Base64 for the report. Cookies and storage belong to the open site, so a page of
 * that site is opened first.
 */
public class BrowserFeaturesPage extends ControlsPage {

    public BrowserFeaturesPage(WebDriver driver) {
        super(driver);
    }

    public BrowserFeaturesPage open() {
        openPage("controls.home.url", "the-internet/index.html");
        waitVisibility(By.tagName("h1"));
        return this;
    }

    public BrowserFeaturesPage addCookie(String name, String value) {
        step("Add the cookie " + name + "=" + value + " and reload");
        driver.manage().addCookie(new Cookie(name, value));
        driver.navigate().refresh();
        return this;
    }

    /** The cookie's value, or null when there is none. */
    public String cookieValue(String name) {
        Cookie cookie = driver.manage().getCookieNamed(name);
        return cookie == null ? null : cookie.getValue();
    }

    public BrowserFeaturesPage deleteAllCookies() {
        step("Delete every cookie");
        driver.manage().deleteAllCookies();
        return this;
    }

    public int cookieCount() {
        return driver.manage().getCookies().size();
    }

    public BrowserFeaturesPage storeAndReload(String key, String value) {
        step("Put " + key + "=" + value + " in local and session storage, then reload");
        ((JavascriptExecutor) driver).executeScript(
                "localStorage.setItem(arguments[0], arguments[1]); sessionStorage.setItem(arguments[0], arguments[1]);", key, value);
        driver.navigate().refresh();
        return this;
    }

    public Object localStorageItem(String key) {
        return ((JavascriptExecutor) driver).executeScript("return localStorage.getItem(arguments[0]);", key);
    }

    public Object sessionStorageItem(String key) {
        return ((JavascriptExecutor) driver).executeScript("return sessionStorage.getItem(arguments[0]);", key);
    }

    /** Saves a screenshot of the window in target/screenshots and returns its bytes. */
    public byte[] saveWindowScreenshot(String fileName) throws IOException {
        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Files.write(Files.createDirectories(Path.of("target", "screenshots")).resolve(fileName), png);
        checked("Saved a screenshot of the window: target/screenshots/" + fileName);
        return png;
    }

    /** A screenshot of the page's heading only. */
    public byte[] headingScreenshot() {
        return driver.findElement(By.tagName("h1")).getScreenshotAs(OutputType.BYTES);
    }

    public String base64Screenshot() {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
    }
}
