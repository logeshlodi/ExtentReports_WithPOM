package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * the-internet's dynamic controls: Remove and Add take the check box away and bring it back, Enable
 * makes the text field usable, each after about three seconds. Explicit waits for invisibility,
 * visibility, clickability and text.
 */
public class DynamicControlsPage extends ControlsPage {

    private final By checkbox = By.id("checkbox");
    private final By checkboxButton = By.cssSelector("#checkbox-example button");
    private final By input = By.cssSelector("#input-example input");
    private final By message = By.id("message");

    public DynamicControlsPage(WebDriver driver) {
        super(driver);
    }

    public DynamicControlsPage open() {
        openPage("controls.dynamiccontrols.url", "the-internet/dynamic_controls.html");
        waitVisibility(checkboxButton);
        return this;
    }

    public String removeCheckbox() {
        step("Press Remove and wait for the check box to go");
        click(checkboxButton);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(checkbox));
        wait.until(ExpectedConditions.textToBe(message, "It's gone!"));
        checked("Message: It's gone!");
        return driver.findElement(message).getText();
    }

    public String addCheckbox() {
        step("Press Add and wait for the check box to come back");
        wait.until(ExpectedConditions.textToBe(checkboxButton, "Add"));
        click(checkboxButton);
        wait.until(ExpectedConditions.visibilityOfElementLocated(checkbox));
        wait.until(ExpectedConditions.textToBe(message, "It's back!"));
        checked("Message: It's back!");
        return driver.findElement(message).getText();
    }

    public boolean isInputEnabled() {
        return driver.findElement(input).isEnabled();
    }

    public DynamicControlsPage enableAndType(String text) {
        step("Press Enable, wait until the field can be used, and type");
        click(By.cssSelector("#input-example button"));
        wait.until(ExpectedConditions.elementToBeClickable(input)).sendKeys(text);
        checked("Typed into the enabled field");
        return this;
    }

    public String inputValue() {
        return driver.findElement(input).getDomProperty("value");
    }
}
