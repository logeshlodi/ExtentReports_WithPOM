package pages;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import logs.Log;
import practice.PracticeSite;

/**
 * Fluent page object for the Sauce Demo login page (www.saucedemo.com).
 *
 * <p>Fluent = every method returns a page object, so a test reads like a sentence:
 * {@code loginPage.goToURL().loginToURL(user, pass).verifyErrorMessage("...")}.
 * Locators are private By fields, found at the moment they are used (no stale elements).
 *
 * <p>Dec 2026: the page used to be the nopCommerce admin demo, which blocks automated browsers,
 * then a local copy of it. It is now Sauce Labs' Sauce Demo, a public practice shop with the same
 * kind of login checks; its one error box ({@code h3[data-test='error']}) replaced the two
 * nopCommerce messages, so {@code verifyLoginUserName} and {@code verifyLoginPassword} became
 * {@link #verifyErrorMessage(String)}. The console check moved to {@link JavaScriptErrorPage}.
 */
public class LoginPage extends BasePage {

    private final By userNameId = By.id("user-name");
    private final By passwordId = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorMessage = By.cssSelector("h3[data-test='error']");
    private final By menuButton = By.id("react-burger-menu-btn");
    private final By logoutButton = By.id("logout_sidebar_link");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage goToURL() {
        Log.info("Opening the Sauce Demo login page.");
        driver.get(PracticeSite.page("sauce.url", "saucedemo/index.html"));
        waitVisibility(userNameId);
        return this;
    }

    public LoginPage loginToURL(String username, String password) {
        Log.info("Logging in as '" + username + "'.");
        writeText(userNameId, username);
        writeText(passwordId, password);
        click(loginButton);
        return this;
    }

    /**
     * Logs out from the products page. Actions is used to show mouse-move-then-click.
     *
     * <p>Two waits a real app needs: the address changes before the new page can react to clicks,
     * so the menu button is clicked again until the menu opens (an early click is lost); and the
     * menu slides in, so the test waits until the Logout link has stopped moving, because a click
     * at a moving element's old position lands somewhere else.
     */
    public LoginPage goToLoginPage_HomePage() {
        Log.info("Logging out to return to the login page.");
        wait.until(ExpectedConditions.urlContains("inventory"));
        WebElement logout = wait.until(d -> {
            List<WebElement> links = d.findElements(logoutButton);
            if (!links.isEmpty() && links.get(0).isDisplayed()) {
                return links.get(0);
            }
            try {
                d.findElement(menuButton).click();
            } catch (WebDriverException e) {
                // Not there yet, or covered by the opening menu: look again on the next poll.
            }
            return null;
        });
        AtomicReference<Rectangle> last = new AtomicReference<>();
        wait.until(d -> logout.getRect().equals(last.getAndSet(logout.getRect())));
        new Actions(driver).moveToElement(logout).click().perform();
        return this;
    }

    public LoginPage verifyOnLoginPage() {
        Log.info("Verifying the login page is shown.");
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("inventory")));
        assertThat(waitVisibility(loginButton).isDisplayed()).isTrue();
        return this;
    }

    public LoginPage verifyErrorMessage(String expectedText) {
        Log.info("Verifying the error message.");
        assertThat(readText(errorMessage)).isEqualTo(expectedText);
        return this;
    }
}
