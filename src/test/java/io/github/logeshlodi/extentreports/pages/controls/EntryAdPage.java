package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * the-internet's entry ad: a modal window that is part of the page (not a browser dialog), found
 * like any other element. It grows in with an animation, so an early click can miss.
 */
public class EntryAdPage extends ControlsPage {

    private final By modal = By.id("modal");
    private final By close = By.xpath("//div[@id='modal']//div[@class='modal-footer']/p[text()='Close']");

    public EntryAdPage(WebDriver driver) {
        super(driver);
    }

    public EntryAdPage open() {
        openPage("controls.entryad.url", "the-internet/entry_ad.html");
        return this;
    }

    public String modalTitle() {
        String title = waitVisibility(modal).findElement(By.tagName("h3")).getText();
        checked("The modal window is open: " + title);
        return title;
    }

    public EntryAdPage closeModal() {
        step("Close the modal window");
        WebElement window = waitVisibility(modal);
        wait.ignoring(ElementClickInterceptedException.class).ignoring(ElementNotInteractableException.class)
                .until(browser -> {
                    if (window.isDisplayed()) {
                        browser.findElement(close).click();
                    }
                    return !window.isDisplayed();
                });
        return this;
    }

    public boolean isModalShown() {
        boolean shown = driver.findElement(modal).isDisplayed();
        checked("Modal shown: " + shown);
        return shown;
    }
}
