package testCases;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import pageObjects.LoginPageObjects;
import practice.PracticeSite;
import tests.BaseTest;

/**
 * Login with a PageFactory page object (pageObjects.LoginPageObjects).
 *
 * <p>The site used to be phptravels.net, which now blocks automated browsers, so the test uses the
 * bundled travel practice page with the same locators. Thread.sleep was replaced with explicit waits.
 */
public class LoginTestCase extends BaseTest {

    static final String EMAIL = "learner@example.com";
    static final String PASSWORD = "Practice@123";

    @Test(groups = "local", description = "PageFactory: log in to the travel demo")
    public void login() {
        WebDriver driver = getDriver();
        driver.get(PracticeSite.url("travel/login.html"));

        new LoginPageObjects(driver).login(EMAIL, PASSWORD);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.urlContains("dashboard.html"));
        assertThat(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("welcome"))).getText())
                .contains(EMAIL);
    }

    @Test(groups = "local", description = "PageFactory: a wrong password shows an error")
    public void loginWithWrongPassword() {
        WebDriver driver = getDriver();
        driver.get(PracticeSite.url("travel/login.html"));

        new LoginPageObjects(driver).login(EMAIL, "wrong-password");

        assertThat(new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("login-error"))).getText())
                .isEqualTo("Wrong credentials. Try again.");
    }
}
