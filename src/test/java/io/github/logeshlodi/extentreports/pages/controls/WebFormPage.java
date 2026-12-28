package io.github.logeshlodi.extentreports.pages.controls;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Selenium's web form (www.selenium.dev/selenium/web/web-form.html): text field, password, text
 * area, a disabled and a read-only field, and Submit ("Received!" on the next page). Read a field
 * with its {@code value} property; {@code getText()} is for text between tags.
 */
public class WebFormPage extends ControlsPage {

    private final By text = By.name("my-text");
    private final By password = By.name("my-password");
    private final By textArea = By.name("my-textarea");
    private final By disabled = By.name("my-disabled");
    private final By readOnly = By.name("my-readonly");
    private final By submit = By.cssSelector("button[type='submit']");
    private final By message = By.id("message");

    public WebFormPage(WebDriver driver) {
        super(driver);
    }

    public WebFormPage open() {
        openPage("controls.webform.url", "seleniumdev/web-form.html");
        waitVisibility(text);
        return this;
    }

    public WebFormPage typeText(String value) {
        step("Type '" + value + "' into the text field");
        driver.findElement(text).sendKeys(value);
        return this;
    }

    public String textValue() {
        return driver.findElement(text).getDomProperty("value");
    }

    public WebFormPage fillPasswordAndTextArea(String passwordValue, String textAreaValue) {
        step("Type a password and two lines into the text area");
        driver.findElement(password).sendKeys(passwordValue);
        driver.findElement(textArea).sendKeys(textAreaValue);
        return this;
    }

    public String textAreaValue() {
        return driver.findElement(textArea).getDomProperty("value");
    }

    public WebFormPage verifyDisabledAndReadOnlyFields() {
        assertThat(driver.findElement(disabled).isEnabled()).as("disabled field").isFalse();
        WebElement field = driver.findElement(readOnly);
        assertThat(field.getDomProperty("value")).isEqualTo("Readonly input");
        assertThat(field.getDomAttribute("readonly")).as("readonly attribute").isNotNull();
        checked("The disabled field is disabled and the read-only field keeps its text");
        return this;
    }

    public WebFormPage submitAndVerifyReceived() {
        step("Press Submit");
        click(submit);
        assertThat(readText(message)).isEqualTo("Received!");
        checked("The form was received");
        return this;
    }
}
