package io.github.logeshlodi.extentreports.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

/**
 * PageFactory page object for "My Info" in the OrangeHRM demo: open it from the side menu, go to
 * the Contact Details tab, change the city and the mobile number, save.
 * Getters expose elements the test needs to wait on; actions stay in methods.
 *
 * <p>Dec 2026: this was the "My Profile" page of phptravels.net (then a local copy of it), which
 * blocks automated browsers. OrangeHRM's inputs have no id, name or type, so each one is found from
 * its label: the label's input group, then the input inside it. The saved values load after the
 * page, behind a loader ({@link #loader()}), so the test waits for the loader to go first.
 */
public class UpdateProfilePage {

    @FindBy(xpath = "//ul[contains(@class,'oxd-main-menu')]//a[contains(.,'My Info')]")
    private WebElement myInfoLink;

    @FindBy(linkText = "Contact Details")
    private WebElement contactDetailsTab;

    @FindBy(xpath = "//label[text()='Mobile']/ancestor::div[contains(@class,'oxd-input-group')]//input")
    private WebElement mobileInput;

    @FindBy(xpath = "//label[text()='City']/ancestor::div[contains(@class,'oxd-input-group')]//input")
    private WebElement cityInput;

    @FindBy(xpath = "//form//button[@type='submit'][contains(.,'Save')]")
    private WebElement submitButton;

    @FindBy(css = ".oxd-toast .oxd-text--toast-message")
    private WebElement toastMessage;

    // OrangeHRM writes a field's validation error ("Should not exceed 25 characters", "Already
    // exists"...) under the field. A list field is never null: it is empty when nothing matches.
    @FindBy(css = "form .oxd-input-field-error-message")
    private List<WebElement> fieldErrors;

    public UpdateProfilePage(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    /** The overlay OrangeHRM shows while a form's saved values load. */
    public static By loader() {
        return By.cssSelector(".oxd-form-loader");
    }

    public WebElement myInfoLink() {
        return myInfoLink;
    }

    public WebElement contactDetailsTab() {
        return contactDetailsTab;
    }

    public WebElement submitButton() {
        return submitButton;
    }

    public WebElement toastMessage() {
        return toastMessage;
    }

    /** True once the "saved" toast shows. A missing element is "not yet", not an error. */
    public boolean isToastMessageShown() {
        try {
            return toastMessage.isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /** The form's validation errors, each as "Label: message", e.g. "Work Email: Already exists". */
    public List<String> fieldErrors() {
        return fieldErrors.stream()
                .map(error -> error.findElement(By.xpath("./ancestor::div[contains(@class,'oxd-input-group')]//label")).getText()
                        + ": " + error.getText())
                .toList();
    }

    public void openMyInfo() {
        myInfoLink.click();
    }

    public void openContactDetails() {
        contactDetailsTab.click();
    }

    public void enterDetails(String mobileNumber, String cityName) {
        replaceText(mobileInput, mobileNumber);
        replaceText(cityInput, cityName);
    }

    /**
     * Replaces a field's text the way a user would: delete what is there, then type.
     *
     * <p>Why not {@code clear()}: OrangeHRM is a Vue app, and clear() empties the input without the
     * key events Vue listens to, so Vue keeps the old value and the typed text was added to it
     * ("Mobile: Should not exceed 25 characters"). Backspaces are real key presses, on every OS.
     */
    private static void replaceText(WebElement field, String text) {
        String currentValue = field.getDomProperty("value");
        field.sendKeys(Keys.END);
        field.sendKeys(Keys.BACK_SPACE.toString().repeat(currentValue == null ? 0 : currentValue.length()));
        field.sendKeys(text);
    }

    /** WebElement.submit() submits the form the element belongs to, like pressing Enter. */
    public void submit() {
        submitButton.submit();
    }
}
