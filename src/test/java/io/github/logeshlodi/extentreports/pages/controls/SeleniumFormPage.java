package io.github.logeshlodi.extentreports.pages.controls;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

/**
 * Selenium's form page (www.selenium.dev/selenium/web/formPage.html): real {@code <select>}
 * drop-downs (one a multi-select), check boxes, radio buttons and text areas.
 */
public class SeleniumFormPage extends ControlsPage {

    private final By numbers = By.name("selectomatic");
    private final By breakfast = By.id("multi");
    private final By snacks = By.name("snack");

    public SeleniumFormPage(WebDriver driver) {
        super(driver);
    }

    public SeleniumFormPage open() {
        openPage("controls.formpage.url", "seleniumdev/formPage.html");
        waitVisibility(numbers);
        return this;
    }

    /** {@link Select} drives a real {@code <select>}: by visible text, value or index. */
    public SeleniumFormPage selectNumber(String visibleText) {
        step("Select '" + visibleText + "' in the numbers drop-down");
        new Select(driver.findElement(numbers)).selectByVisibleText(visibleText);
        return this;
    }

    public SeleniumFormPage selectNumberByValue(String value) {
        step("Select the option with value '" + value + "'");
        new Select(driver.findElement(numbers)).selectByValue(value);
        return this;
    }

    public String selectedNumber() {
        String selected = new Select(driver.findElement(numbers)).getFirstSelectedOption().getText();
        checked("Numbers drop-down shows " + selected);
        return selected;
    }

    public int numberOptionCount() {
        return new Select(driver.findElement(numbers)).getOptions().size();
    }

    public List<String> selectedBreakfast() {
        return new Select(driver.findElement(breakfast)).getAllSelectedOptions().stream().map(WebElement::getText).toList();
    }

    public SeleniumFormPage chooseBreakfast(String... items) {
        step("Clear the multi-select and choose " + String.join(", ", items));
        Select select = new Select(driver.findElement(breakfast));
        select.deselectAll();
        for (String item : items) {
            select.selectByVisibleText(item);
        }
        checked("Chosen: " + selectedBreakfast());
        return this;
    }

    public SeleniumFormPage toggleCheckbox(String id) {
        step("Click the check box #" + id);
        driver.findElement(By.id(id)).click();
        return this;
    }

    public boolean isChecked(String id) {
        return driver.findElement(By.id(id)).isSelected();
    }

    public boolean isEnabled(String id) {
        return driver.findElement(By.id(id)).isEnabled();
    }

    public SeleniumFormPage chooseSnack(String id) {
        step("Choose the radio button #" + id);
        driver.findElement(By.id(id)).click();
        return this;
    }

    /** The value of the chosen radio button in the "snack" group. */
    public String chosenSnack() {
        String value = driver.findElements(snacks).stream().filter(WebElement::isSelected)
                .map(radio -> radio.getDomAttribute("value")).findFirst().orElse("none");
        checked("Chosen snack: " + value);
        return value;
    }

    public SeleniumFormPage typeIntoEmptyTextArea(String text) {
        step("Type into the empty text area");
        driver.findElement(By.id("emptyTextArea")).sendKeys(text);
        return this;
    }

    /** Select all (Ctrl+A, Cmd+A on a Mac) and type over it. */
    public SeleniumFormPage replaceTextAreaText(String text) {
        step("Select all in the text area and type '" + text + "'");
        Keys selectAll = Platform.getCurrent().is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL;
        driver.findElement(By.id("emptyTextArea")).sendKeys(Keys.chord(selectAll, "a"));
        driver.findElement(By.id("emptyTextArea")).sendKeys(text);
        return this;
    }

    public String textAreaValue() {
        return driver.findElement(By.id("emptyTextArea")).getDomProperty("value");
    }
}
