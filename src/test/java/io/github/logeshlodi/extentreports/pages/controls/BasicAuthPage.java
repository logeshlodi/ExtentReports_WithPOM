package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.extentreports.practice.PracticeSiteServer;

/**
 * the-internet's basic auth page. The browser's own login pop-up is not part of the page, so
 * Selenium can't type into it; the login goes in the address instead
 * ({@code https://user:password@host/...}). admin / admin is the demo login the site prints.
 */
public class BasicAuthPage extends ControlsPage {

    public BasicAuthPage(WebDriver driver) {
        super(driver);
    }

    public BasicAuthPage openWithDemoLogin() {
        String address = PracticeSiteServer.page("controls.basicauth.url", "the-internet/basic_auth.html");
        step("Open the basic auth page with the demo login in the address");
        driver.get(address.replaceFirst("://", "://admin:admin@"));
        return this;
    }

    public String message() {
        String text = readText(By.cssSelector(".example p"));
        checked("The page says: " + text);
        return text;
    }
}
