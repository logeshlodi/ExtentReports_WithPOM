package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * the-internet's JavaScript alerts page: an alert, a confirm and a prompt, each a browser dialog
 * handled with {@code switchTo().alert()} (wait for it first). #result says what happened.
 */
public class JavaScriptAlertsPage extends ControlsPage {

    private final By result = By.id("result");

    public JavaScriptAlertsPage(WebDriver driver) {
        super(driver);
    }

    public JavaScriptAlertsPage open() {
        openPage("controls.alerts.url", "the-internet/javascript_alerts.html");
        waitVisibility(By.xpath("//button[text()='Click for JS Alert']"));
        return this;
    }

    private Alert openDialog(String buttonText) {
        step("Click '" + buttonText + "'");
        click(By.xpath("//button[text()='" + buttonText + "']"));
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    /** Accepts the alert and returns its text. */
    public String acceptAlert() {
        Alert alert = openDialog("Click for JS Alert");
        String text = alert.getText();
        alert.accept();
        step("Accepted the alert '" + text + "'");
        return text;
    }

    public JavaScriptAlertsPage dismissConfirm() {
        openDialog("Click for JS Confirm").dismiss();
        step("Dismissed the confirm (Cancel)");
        return this;
    }

    public JavaScriptAlertsPage answerPrompt(String answer) {
        Alert prompt = openDialog("Click for JS Prompt");
        prompt.sendKeys(answer);
        prompt.accept();
        step("Typed '" + answer + "' into the prompt");
        return this;
    }

    public String result() {
        String text = readText(result);
        checked("Result: " + text);
        return text;
    }
}
