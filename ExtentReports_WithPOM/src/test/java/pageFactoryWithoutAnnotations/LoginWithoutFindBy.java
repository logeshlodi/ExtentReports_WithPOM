package pageFactoryWithoutAnnotations;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import config.Config;
import practice.PracticeSite;
import tests.BaseTest;

/**
 * PageFactory without any annotation: a WebElement field with no {@code @FindBy} is looked up
 * by an element whose id or name equals the field name. Here {@code username} and
 * {@code password} match the inputs' name, and {@code btnLogin} matches the button's id.
 *
 * <p>Why it is only a learning example: renaming a Java field silently changes the locator.
 * Real page objects should say what they look for with {@code @FindBy} or a {@code By}.
 */
public class LoginWithoutFindBy extends BaseTest {

    // Instance fields (the old version used static ones, which PageFactory shares across tests).
    private WebElement username;
    private WebElement password;
    private WebElement btnLogin;

    @Test(groups = "local", description = "PageFactory with no @FindBy: fields found by id or name")
    public void login() {
        WebDriver driver = getDriver();
        driver.get(PracticeSite.url("hrm/login.html"));
        PageFactory.initElements(driver, this);

        username.sendKeys("learner");
        password.sendKeys("Practice@123");
        btnLogin.click();

        assertThat(wait(driver).until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h6"))).getText())
                .isEqualTo("Dashboard");
    }

    /**
     * The same idea on the public OrangeHRM demo (needs the internet, run with -Plive).
     * Its login button has no id or name, so it is found with an explicit By.
     */
    @Test(groups = "live", description = "Live OrangeHRM demo: PageFactory with no @FindBy")
    public void loginLiveOrangeHrm() {
        WebDriver driver = getDriver();
        driver.get(Config.get("hrm.live.url"));
        PageFactory.initElements(driver, this);

        // The demo is a single-page app: wait until the form has been drawn.
        wait(driver).until(ExpectedConditions.visibilityOf(username));
        username.sendKeys(Config.get("hrm.live.username"));
        password.sendKeys(Config.get("hrm.live.password"));
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        wait(driver).until(ExpectedConditions.urlContains("/dashboard"));
        assertThat(driver.getCurrentUrl()).contains("/dashboard");
    }

    private static WebDriverWait wait(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(30));
    }
}
