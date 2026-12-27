package pageObjects;

import org.openqa.selenium.By;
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
public class UpdateProfileObjects {

    @FindBy(xpath = "//ul[contains(@class,'oxd-main-menu')]//a[contains(.,'My Info')]")
    private WebElement myInfo;

    @FindBy(linkText = "Contact Details")
    private WebElement contactDetailsTab;

    @FindBy(xpath = "//label[text()='Mobile']/ancestor::div[contains(@class,'oxd-input-group')]//input")
    private WebElement mobile;

    @FindBy(xpath = "//label[text()='City']/ancestor::div[contains(@class,'oxd-input-group')]//input")
    private WebElement city;

    @FindBy(xpath = "//form//button[@type='submit'][contains(.,'Save')]")
    private WebElement submitButton;

    @FindBy(css = ".oxd-toast .oxd-text--toast-message")
    private WebElement message;

    public UpdateProfileObjects(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    /** The overlay OrangeHRM shows while a form's saved values load. */
    public static By loader() {
        return By.cssSelector(".oxd-form-loader");
    }

    public WebElement myInfoLink() {
        return myInfo;
    }

    public WebElement contactDetailsTab() {
        return contactDetailsTab;
    }

    public WebElement submitButton() {
        return submitButton;
    }

    public WebElement message() {
        return message;
    }

    public void openMyInfo() {
        myInfo.click();
    }

    public void openContactDetails() {
        contactDetailsTab.click();
    }

    public void enterDetails(String phone, String cityName) {
        mobile.clear();
        mobile.sendKeys(phone);
        city.clear();
        city.sendKeys(cityName);
    }

    /** WebElement.submit() submits the form the element belongs to, like pressing Enter. */
    public void submit() {
        submitButton.submit();
    }
}
