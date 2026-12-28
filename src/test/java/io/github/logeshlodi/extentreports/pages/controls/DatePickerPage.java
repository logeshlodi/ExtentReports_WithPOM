package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * jQuery UI's date picker: click the field, the calendar is a table with one link per day.
 * {@code .//} searches inside the calendar; {@code //} would search the whole page.
 */
public class DatePickerPage extends ControlsPage {

    private final By field = By.id("datepicker");

    public DatePickerPage(WebDriver driver) {
        super(driver);
    }

    public DatePickerPage open() {
        openPage("controls.datepicker.url", "jqueryui/datepicker-default.html");
        waitVisibility(field);
        return this;
    }

    /** Picks {@code day} of the month the calendar opens on; returns the field's value (MM/DD/YYYY). */
    public String pickDay(String day) {
        step("Open the calendar and pick day " + day);
        click(field);
        WebElement calendar = waitVisibility(By.className("ui-datepicker-calendar"));
        calendar.findElement(By.xpath(".//td/a[text()='" + day + "']")).click();
        String value = driver.findElement(field).getDomProperty("value");
        checked("The field holds " + value);
        return value;
    }
}
