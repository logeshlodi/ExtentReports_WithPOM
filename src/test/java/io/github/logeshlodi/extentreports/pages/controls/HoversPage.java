package io.github.logeshlodi.extentreports.pages.controls;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** the-internet's hovers page: each picture shows its caption only while the mouse is over it. */
public class HoversPage extends ControlsPage {

    private final By figures = By.cssSelector(".figure");

    public HoversPage(WebDriver driver) {
        super(driver);
    }

    public HoversPage open() {
        openPage("controls.hovers.url", "the-internet/hovers.html");
        waitVisibility(figures);
        return this;
    }

    public boolean isCaptionShown(int figureNumber) {
        return caption(figureNumber).isDisplayed();
    }

    /** Hovers picture {@code figureNumber} (1 to 3) and returns its caption. */
    public String hoverAndReadCaption(int figureNumber) {
        List<WebElement> all = driver.findElements(figures);
        step("Hover picture " + figureNumber);
        new Actions(driver).moveToElement(all.get(figureNumber - 1)).perform();
        String text = wait.until(ExpectedConditions.visibilityOf(caption(figureNumber))).getText();
        checked("Caption: " + text);
        return text;
    }

    private WebElement caption(int figureNumber) {
        return driver.findElements(figures).get(figureNumber - 1).findElement(By.cssSelector(".figcaption h5"));
    }
}
