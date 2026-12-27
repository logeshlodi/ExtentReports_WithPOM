package io.github.logeshlodi.extentreports.pagefactory;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.extentreports.config.Config;
import io.github.logeshlodi.extentreports.practice.PracticeSiteServer;
import io.github.logeshlodi.extentreports.tests.BaseTest;

/**
 * PageFactory without any annotation: a WebElement field with no {@code @FindBy} is looked up
 * by an element whose id or name equals the field name. Here {@code username} and
 * {@code password} match the inputs' name on the OrangeHRM demo login page.
 *
 * <p>Why it is only a learning example: renaming a Java field silently changes the locator, and an
 * element with neither an id nor a name cannot be found this way at all. OrangeHRM's Login button
 * is such an element, so it is found with an explicit By.
 *
 * <p>Dec 2026: the local-only {@code login()} (a practice page whose button had a {@code btnLogin}
 * id) and the live-only {@code loginLiveOrangeHrm()} became this one test. It runs on the live
 * OrangeHRM demo by default, and on its local copy (same names, a button with no id) with
 * {@code -Dsite=local}.
 */
public class LoginWithoutFindByTest extends BaseTest {

    // Instance fields (the old version used static ones, which PageFactory shares across tests).
    private WebElement username;
    private WebElement password;

    @Test(groups = {"local", "live"}, description = "OrangeHRM demo: PageFactory with no @FindBy, fields found by name")
    public void login() {
        WebDriver driver = getDriver();
        driver.get(PracticeSiteServer.page("hrm.url", "hrm/auth/login.html"));
        PageFactory.initElements(driver, this);

        // The demo is a single-page app: wait until the form has been drawn.
        wait(driver).until(ExpectedConditions.visibilityOf(username));
        username.sendKeys(Config.get("hrm.username"));
        password.sendKeys(Config.get("hrm.password"));
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        wait(driver).until(ExpectedConditions.urlContains("/dashboard"));
        assertThat(wait(driver).until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h6"))).getText())
                .isEqualTo("Dashboard");
    }

    private static WebDriverWait wait(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(30));
    }
}
