package testCases;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import config.Config;
import pageObjects.LoginPageObjects;
import tests.BaseTest;

/**
 * Login with a PageFactory page object (pageObjects.LoginPageObjects).
 *
 * <p>Dec 2026: the site used to be phptravels.net, which blocks automated browsers, then a local
 * copy of it. The tests now log in to the public OrangeHRM demo (Admin / admin123, printed on its
 * login page), or its local copy with {@code -Dsite=local}. Thread.sleep was replaced with
 * explicit waits.
 */
public class LoginTestCase extends BaseTest {

    @Test(groups = {"local", "live"}, description = "PageFactory: log in to the OrangeHRM demo")
    public void login() {
        WebDriver driver = getDriver();
        new LoginPageObjects(driver).open().loginAsDemoAdmin();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait.until(ExpectedConditions.urlContains("/dashboard"));
        assertThat(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("h6.oxd-topbar-header-breadcrumb-module"))).getText())
                .isEqualTo("Dashboard");
    }

    @Test(groups = {"local", "live"}, description = "PageFactory: a wrong password shows an error")
    public void loginWithWrongPassword() {
        WebDriver driver = getDriver();
        new LoginPageObjects(driver).open().login(Config.get("hrm.username"), "wrong-password");

        assertThat(new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-alert-content-text"))).getText())
                .isEqualTo("Invalid credentials");
    }
}
