package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * jQuery UI's tooltip demo. A browser's own tooltip is the {@code title} attribute: read it. A
 * tooltip drawn by the page appears as an element while the mouse is over the field: hover, wait.
 */
public class TooltipPage extends ControlsPage {

    private final By age = By.id("age");

    public TooltipPage(WebDriver driver) {
        super(driver);
    }

    public TooltipPage open() {
        openPage("controls.tooltip.url", "jqueryui/tooltip-default.html");
        waitVisibility(age);
        return this;
    }

    public String ageTitle() {
        return driver.findElement(age).getDomAttribute("title");
    }

    public String hoverAgeAndReadTooltip() {
        String title = ageTitle();
        step("Hover the age field");
        new Actions(driver).moveToElement(driver.findElement(age)).perform();
        // Wait for the tooltip with this text: on the way to the field the mouse can pass another
        // element with a tooltip, which may still be fading out.
        String text = readText(By.xpath("//div[contains(@class,'ui-tooltip-content')][normalize-space()=\"" + title + "\"]"));
        checked("Tooltip: " + text);
        return text;
    }
}
