package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * jQuery UI's selectmenu demo: a custom drop-down drawn over a hidden {@code <select>} (React-Select
 * and Material UI work the same way). {@code Select} can't drive it, so click it open and click the
 * option, like a user.
 */
public class SelectMenuPage extends ControlsPage {

    private final By speedButton = By.id("speed-button");

    public SelectMenuPage(WebDriver driver) {
        super(driver);
    }

    public SelectMenuPage open() {
        openPage("controls.selectmenu.url", "jqueryui/selectmenu-default.html");
        wait.until(ExpectedConditions.elementToBeClickable(speedButton));
        return this;
    }

    public String shownSpeed() {
        return readText(speedButton);
    }

    public SelectMenuPage chooseSpeed(String speed) {
        step("Open the speed drop-down and click '" + speed + "'");
        click(speedButton);
        click(By.xpath("//ul[@id='speed-menu']//div[normalize-space()='" + speed + "']"));
        checked("The drop-down shows " + shownSpeed());
        return this;
    }

    /** The hidden {@code <select>} behind the widget. getText() of a hidden element is "", so read its value. */
    public String hiddenSelectValue() {
        return driver.findElement(By.id("speed")).getDomProperty("value");
    }
}
