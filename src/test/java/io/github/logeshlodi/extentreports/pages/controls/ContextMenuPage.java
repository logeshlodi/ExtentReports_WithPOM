package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** the-internet's context menu page: a right click in the box opens the site's own alert. */
public class ContextMenuPage extends ControlsPage {

    public ContextMenuPage(WebDriver driver) {
        super(driver);
    }

    public ContextMenuPage open() {
        openPage("controls.contextmenu.url", "the-internet/context_menu.html");
        waitVisibility(By.id("hot-spot"));
        return this;
    }

    /** Right clicks the box and returns the alert's text (and accepts it). */
    public String rightClickBox() {
        step("Right click the box");
        new Actions(driver).contextClick(driver.findElement(By.id("hot-spot"))).perform();
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.accept();
        checked("The site's alert said: " + text);
        return text;
    }
}
