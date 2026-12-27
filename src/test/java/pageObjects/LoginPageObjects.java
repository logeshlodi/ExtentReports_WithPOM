package pageObjects;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.How;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import config.Config;
import practice.PracticeSite;

/**
 * Page object built with PageFactory and {@code @FindBy}, for the OrangeHRM demo login page.
 *
 * <p>PageFactory fills each field with a proxy; the real element is looked up each time the
 * field is used, so it is never stale.
 *
 * <p>Changed from the old version: the fields used to be {@code public static}. A static field is
 * shared by every test and every thread, so two parallel tests would overwrite each other's
 * elements. Fields are now private instance fields set in the constructor.
 *
 * <p>Dec 2026: the page used to be phptravels.net (then a local copy of it), which blocks automated
 * browsers. It is now the public OrangeHRM demo, a similar "log in, then edit your profile" app;
 * the email field became {@code username}, the name OrangeHRM uses. The submit locator is unchanged.
 */
public class LoginPageObjects {

    // Two ways to write the same locator: the long form with How, and the short form.
    @FindBy(how = How.NAME, using = "username")
    private WebElement username;

    @FindBy(name = "password")
    private WebElement password;

    @FindBy(xpath = "//*[@type='submit'][1]")
    private WebElement submitButton;

    private final WebDriver driver;

    public LoginPageObjects(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    /** Opens the login page: the live OrangeHRM demo, or its local copy with -Dsite=local. */
    public LoginPageObjects open() {
        driver.get(PracticeSite.page("hrm.url", "hrm/auth/login.html"));
        // A single-page app: the form is drawn after the page loads.
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.visibilityOf(username));
        return this;
    }

    /** Logs in with the demo login printed on the OrangeHRM login page (config.properties). */
    public void loginAsDemoAdmin() {
        login(Config.get("hrm.username"), Config.get("hrm.password"));
    }

    public void login(String user, String userPassword) {
        username.clear();
        username.sendKeys(user);
        password.clear();
        password.sendKeys(userPassword);
        submitButton.click();
    }
}
