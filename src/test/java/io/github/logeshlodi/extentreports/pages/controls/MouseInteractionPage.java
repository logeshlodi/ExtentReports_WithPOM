package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * Selenium's mouse interaction page (the page the Selenium documentation's mouse examples use):
 * double click, right click, hover, drag and drop with {@link Actions}. The page writes what
 * happened into #click-status, #move-status and #drop-status.
 */
public class MouseInteractionPage extends ControlsPage {

    private final By clickable = By.id("clickable");

    public MouseInteractionPage(WebDriver driver) {
        super(driver);
    }

    public MouseInteractionPage open() {
        openPage("controls.mouse.url", "seleniumdev/mouse_interaction.html");
        waitVisibility(clickable);
        return this;
    }

    public String doubleClick() {
        step("Double click the field");
        new Actions(driver).doubleClick(driver.findElement(clickable)).perform();
        return status("click-status");
    }

    public String rightClick() {
        step("Right click the field");
        new Actions(driver).contextClick(driver.findElement(clickable)).perform();
        return status("click-status");
    }

    public String hover() {
        step("Move the mouse over the button");
        new Actions(driver).moveToElement(driver.findElement(By.id("hover"))).perform();
        return status("move-status");
    }

    public String dragOntoTarget() {
        step("Drag the box onto the target");
        new Actions(driver).dragAndDrop(driver.findElement(By.id("draggable")), driver.findElement(By.id("droppable"))).perform();
        return status("drop-status");
    }

    private String status(String id) {
        String text = driver.findElement(By.id(id)).getText();
        checked("#" + id + " says " + text);
        return text;
    }
}
