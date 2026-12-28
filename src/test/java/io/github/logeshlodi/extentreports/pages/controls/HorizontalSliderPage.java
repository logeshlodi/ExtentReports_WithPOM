package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * the-internet's horizontal slider (0 to 5 in steps of 0.5; #range shows the value). A drag lands
 * on a different value for each window width, so the keyboard sets exact values.
 */
public class HorizontalSliderPage extends ControlsPage {

    private final By slider = By.cssSelector("input[type='range']");
    private final By value = By.id("range");

    public HorizontalSliderPage(WebDriver driver) {
        super(driver);
    }

    public HorizontalSliderPage open() {
        openPage("controls.slider.url", "the-internet/horizontal_slider.html");
        waitVisibility(slider);
        return this;
    }

    /** Clicks the slider (focus), presses Home, then the right arrow {@code steps} times; returns the value shown. */
    public String moveFromStart(int steps) {
        step("Press Home, then the right arrow " + steps + " times");
        driver.findElement(slider).click();
        driver.findElement(slider).sendKeys(Keys.HOME);
        wait.until(ExpectedConditions.textToBe(value, "0"));
        for (int i = 0; i < steps; i++) {
            driver.findElement(slider).sendKeys(Keys.ARROW_RIGHT);
        }
        String expected = steps % 2 == 0 ? String.valueOf(steps / 2) : (steps / 2) + ".5";
        wait.until(ExpectedConditions.textToBe(value, expected));
        checked("The slider shows " + expected);
        return driver.findElement(value).getText();
    }

    public String moveToEnd() {
        step("Press End");
        driver.findElement(slider).sendKeys(Keys.END);
        wait.until(ExpectedConditions.textToBe(value, "5"));
        checked("The slider is at the end");
        return driver.findElement(value).getText();
    }
}
