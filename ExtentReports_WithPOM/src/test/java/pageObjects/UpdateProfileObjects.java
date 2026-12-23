package pageObjects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

/**
 * PageFactory page object for the "My Profile" part of the travel demo.
 * Getters expose elements the test needs to wait on; actions stay in methods.
 */
public class UpdateProfileObjects {

    @FindBy(xpath = "//a[contains(.,'My Profile')]")
    private WebElement myProfile;

    @FindBy(name = "phone")
    private WebElement phoneNumber;

    @FindBy(name = "city")
    private WebElement city;

    @FindBy(xpath = "//button[@type='submit'][contains(.,'Update Profile')]")
    private WebElement submitButton;

    @FindBy(id = "profile-message")
    private WebElement message;

    public UpdateProfileObjects(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    public WebElement myProfileLink() {
        return myProfile;
    }

    public WebElement submitButton() {
        return submitButton;
    }

    public WebElement message() {
        return message;
    }

    public void openMyProfile() {
        myProfile.click();
    }

    public void enterDetails(String phone, String cityName) {
        phoneNumber.clear();
        phoneNumber.sendKeys(phone);
        city.clear();
        city.sendKeys(cityName);
    }

    /** WebElement.submit() submits the form the element belongs to, like pressing Enter. */
    public void submit() {
        submitButton.submit();
    }
}
