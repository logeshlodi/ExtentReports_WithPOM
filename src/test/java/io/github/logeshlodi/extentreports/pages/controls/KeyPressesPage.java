package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * the-internet's key presses page: #result names the last key pressed ("You entered: SPACE").
 * Single keys with {@code sendKeys}, held keys with {@code Actions.keyDown/keyUp}, shortcuts with
 * {@code Keys.chord}.
 */
public class KeyPressesPage extends ControlsPage {

    private final By input = By.id("target");
    private final By result = By.id("result");

    public KeyPressesPage(WebDriver driver) {
        super(driver);
    }

    public KeyPressesPage open() {
        openPage("controls.keypresses.url", "the-internet/key_presses.html");
        waitVisibility(input);
        return this;
    }

    /** Presses one key and waits until the page names it; returns the page's text. */
    public String press(CharSequence key, String expectedName) {
        step("Press " + expectedName);
        driver.findElement(input).sendKeys(key);
        wait.until(ExpectedConditions.textToBe(result, "You entered: " + expectedName));
        return driver.findElement(result).getText();
    }

    public KeyPressesPage typeWithShift(String heldText, String plainText) {
        step("Type '" + heldText + "' with Shift held down, then '" + plainText + "'");
        new Actions(driver).click(driver.findElement(input)).keyDown(Keys.SHIFT).sendKeys(heldText).keyUp(Keys.SHIFT)
                .sendKeys(plainText).perform();
        return this;
    }

    public KeyPressesPage clearWithShortcut() {
        step("Select all and press Backspace");
        Keys selectAll = Platform.getCurrent().is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL;
        driver.findElement(input).sendKeys(Keys.chord(selectAll, "a"));
        driver.findElement(input).sendKeys(Keys.BACK_SPACE);
        return this;
    }

    public String fieldValue() {
        String value = driver.findElement(input).getDomProperty("value");
        checked("The field holds '" + value + "'");
        return value;
    }
}
