package pages;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import logs.JSErrorLogs;
import logs.Log;
import practice.PracticeSite;

/**
 * Fluent page object for the store admin login page.
 *
 * <p>Fluent = every method returns a page object, so a test reads like a sentence:
 * {@code loginPage.goToURL().loginToURL(user, pass).verifyLoginUserName("...")}.
 * Locators are private By fields, found at the moment they are used (no stale elements).
 *
 * <p>The page used to be the nopCommerce admin demo, which now blocks automated browsers.
 * The bundled practice page keeps the same ids and messages.
 */
public class LoginPage extends BasePage {

    private final By userNameId = By.id("Email");
    private final By passwordId = By.id("Password");
    private final By loginButton = By.xpath("//button[@type='submit']");
    private final By errorMessageUsername = By.id("Email-error");
    private final By errorMessagePassword = By.xpath("//form/div[1]/ul/li");
    private final By logoutButton = By.xpath("//a[contains(.,'Logout')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage goToURL() {
        Log.info("Opening the store admin login page.");
        driver.get(PracticeSite.url("store-admin/login.html"));
        return this;
    }

    public LoginPage loginToURL(String username, String password) {
        Log.info("Logging in as '" + username + "'.");
        writeText(userNameId, username);
        writeText(passwordId, password);
        click(loginButton);
        return this;
    }

    /** Logs out from the dashboard. Actions is used to show mouse-move-then-click. */
    public LoginPage goToLoginPage_HomePage() {
        Log.info("Logging out to return to the login page.");
        new Actions(driver).moveToElement(waitVisibility(logoutButton)).click().perform();
        return this;
    }

    public LoginPage verifyOnLoginPage() {
        Log.info("Verifying the login page is shown.");
        wait.until(ExpectedConditions.urlContains("store-admin/login.html"));
        assertThat(waitVisibility(userNameId).isDisplayed()).isTrue();
        return this;
    }

    public LoginPage verifyLoginUserName(String expectedText) {
        Log.info("Verifying the email message.");
        assertThat(readText(errorMessageUsername)).isEqualTo(expectedText);
        return this;
    }

    public LoginPage verifyLoginPassword(String expectedText) {
        Log.info("Verifying the credentials message.");
        assertThat(readText(errorMessagePassword)).isEqualTo(expectedText);
        return this;
    }

    /** Checks the browser console for the page's JavaScript error (Chrome only). */
    public LoginPage verifyLogError() {
        if (!JSErrorLogs.isSupported(driver)) {
            Log.info("Browser console logs are only readable in Chrome; check skipped.");
            return this;
        }
        Log.info("Verifying the JavaScript console error.");
        assertThat(JSErrorLogs.isLoginErrorLog(driver)).as("console error logged").isTrue();
        return this;
    }
}
