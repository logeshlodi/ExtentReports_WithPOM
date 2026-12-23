package pageObjects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.How;
import org.openqa.selenium.support.PageFactory;

/**
 * Page object built with PageFactory and {@code @FindBy}.
 *
 * <p>PageFactory fills each field with a proxy; the real element is looked up each time the
 * field is used, so it is never stale.
 *
 * <p>Changed from the old version: the fields used to be {@code public static}. A static field is
 * shared by every test and every thread, so two parallel tests would overwrite each other's
 * elements. Fields are now private instance fields set in the constructor.
 */
public class LoginPageObjects {

    // Two ways to write the same locator: the long form with How, and the short form.
    @FindBy(how = How.NAME, using = "email")
    private WebElement email;

    @FindBy(name = "password")
    private WebElement password;

    @FindBy(xpath = "//*[@type='submit'][1]")
    private WebElement submitButton;

    public LoginPageObjects(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    public void login(String userEmail, String userPassword) {
        email.clear();
        email.sendKeys(userEmail);
        password.clear();
        password.sendKeys(userPassword);
        submitButton.click();
    }
}
