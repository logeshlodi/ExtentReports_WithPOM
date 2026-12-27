package tests;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import config.Config;
import pages.JavaScriptErrorPage;

/**
 * Login scenarios written with the fluent LoginPage. The Extent entry for each test is made
 * by listeners.TestListener from the method name and description.
 *
 * <p>Dec 2026: these ran on a local copy of the nopCommerce admin demo, which blocks automated
 * browsers. They now run on Sauce Labs' public Sauce Demo (users and password printed on its login
 * page), or its local copy with {@code -Dsite=local}, and check Sauce Demo's own messages. The
 * console-error check runs on the-internet's JavaScript error page (see {@link JavaScriptErrorPage}).
 */
public class LoginTest extends BaseTest {

    private static final String USER = Config.get("sauce.username");
    private static final String PASSWORD = Config.get("sauce.password");

    @Test(groups = {"local", "live"}, priority = 3, description = "Valid login, then logout returns to the login page.")
    public void validLoginTest_ValidUserNameValidPassword() {
        loginPage()
                .goToURL()
                .loginToURL(USER, PASSWORD)
                .goToLoginPage_HomePage()
                .verifyOnLoginPage();
    }

    @Test(groups = {"local", "live"}, priority = 0, description = "Invalid login with empty username and password.")
    public void invalidLoginTest_EmptyUser() {
        loginPage()
                .goToURL()
                .loginToURL("", "")
                .verifyErrorMessage("Epic sadface: Username is required");
    }

    @Test(groups = {"local", "live"}, priority = 1, description = "Invalid login with a valid username and a wrong password.")
    public void invalidLoginTest_ValidUserInValidPassword() {
        loginPage()
                .goToURL()
                .loginToURL(USER, "a1")
                .verifyErrorMessage("Epic sadface: Username and password do not match any user in this service");
    }

    @Test(groups = {"local", "live"}, priority = 2, description = "Unknown username and empty password.")
    public void invalidLoginTest_InvalidUserEmptyPassword() {
        loginPage()
                .goToURL()
                .loginToURL("admin", "")
                .verifyErrorMessage("Epic sadface: Password is required");
    }

    @Test(groups = {"local", "live"}, priority = 4, description = "A page whose script fails logs the error to the browser console.")
    public void consoleErrorTest_PageScriptFails() {
        new JavaScriptErrorPage(getDriver())
                .goToURL()
                .verifyLogError();
    }

    /**
     * Data-driven version of the invalid-login checks: one method, many rows. parallel = true
     * lets TestNG run the rows at the same time, which works because each gets its own browser.
     */
    @DataProvider(name = "invalidLogins", parallel = true)
    public Object[][] invalidLogins() {
        return new Object[][] {
                {"", "", "Epic sadface: Username is required"},
                {"admin", "", "Epic sadface: Password is required"},
                {"locked_out_user", PASSWORD, "Epic sadface: Sorry, this user has been locked out."},
        };
    }

    @Test(groups = {"local", "live"}, dataProvider = "invalidLogins", description = "Data-driven: login error messages")
    public void invalidLoginTest_DataDriven(String user, String password, String expectedMessage) {
        loginPage()
                .goToURL()
                .loginToURL(user, password)
                .verifyErrorMessage(expectedMessage);
    }
}
