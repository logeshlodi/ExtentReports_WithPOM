package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.extentreports.practice.PracticeSiteServer;

/**
 * the-internet's multiple windows page: "Click Here" opens a tab titled "New Window". Every window
 * has a handle; keep the first, switch to the new one, close it and switch back.
 */
public class MultipleWindowsPage extends ControlsPage {

    public MultipleWindowsPage(WebDriver driver) {
        super(driver);
    }

    public MultipleWindowsPage open() {
        openPage("controls.windows.url", "the-internet/windows.html");
        waitVisibility(By.linkText("Click Here"));
        return this;
    }

    /** Opens the new tab, reads its heading, closes it and returns to the first window. */
    public String headingInNewTab() {
        String original = driver.getWindowHandle();
        step("Click 'Click Here' and switch to the new tab");
        click(By.linkText("Click Here"));
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        driver.getWindowHandles().stream().filter(handle -> !handle.equals(original)).findFirst()
                .ifPresent(handle -> driver.switchTo().window(handle));
        wait.until(ExpectedConditions.titleIs("New Window"));
        String heading = readText(By.tagName("h3"));
        checked("The new tab shows " + heading);
        driver.close();
        driver.switchTo().window(original);
        step("Closed the tab and switched back");
        return heading;
    }

    /** Selenium 4 opens a tab itself: {@code newWindow(WindowType.TAB)}. Returns how many windows are open. */
    public int openTablesInNewTab() {
        step("Open the tables page in a new tab with Selenium");
        driver.switchTo().newWindow(WindowType.TAB).get(PracticeSiteServer.page("controls.tables.url", "the-internet/tables.html"));
        waitVisibility(By.id("table1"));
        checked("Second tab open");
        return driver.getWindowHandles().size();
    }
}
