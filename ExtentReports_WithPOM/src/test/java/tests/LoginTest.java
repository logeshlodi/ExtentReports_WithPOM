package tests;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Login scenarios written with the fluent LoginPage. The Extent entry for each test is made
 * by listeners.TestListener from the method name and description.
 */
public class LoginTest extends BaseTest {

    @Test(groups = "local", priority = 3, description = "Valid login, then logout returns to the login page.")
    public void validLoginTest_ValidUserNameValidPassword() {
        loginPage()
                .goToURL()
                .loginToURL("admin@example.com", "admin")
                .goToLoginPage_HomePage()
                .verifyOnLoginPage();
    }

    @Test(groups = "local", priority = 0, description = "Invalid login with empty username and password.")
    public void invalidLoginTest_EmptyUser() {
        loginPage()
                .goToURL()
                .loginToURL("", "")
                .verifyLoginUserName("Please enter your email");
    }

    @Test(groups = "local", priority = 1, description = "Invalid login with a valid username and a wrong password.")
    public void invalidLoginTest_ValidUserInValidPassword() {
        loginPage()
                .goToURL()
                .loginToURL("admin@example.com", "a1")
                .verifyLoginPassword("The credentials provided are incorrect");
    }

    @Test(groups = "local", priority = 2, description = "Invalid email format and empty password; the page also logs a console error.")
    public void invalidLoginTest_InvalidUserEmptyPassword() {
        loginPage()
                .goToURL()
                .loginToURL("admin", "")
                .verifyLoginUserName("Wrong email")
                .verifyLogError();
    }

    /**
     * Data-driven version of the invalid-login checks: one method, many rows. parallel = true
     * lets TestNG run the rows at the same time, which works because each gets its own browser.
     */
    @DataProvider(name = "invalidLogins", parallel = true)
    public Object[][] invalidLogins() {
        return new Object[][] {
                {"", "", "Please enter your email"},
                {"admin", "", "Wrong email"},
                {"not-an-email", "admin", "Wrong email"},
        };
    }

    @Test(groups = "local", dataProvider = "invalidLogins", description = "Data-driven: invalid email messages")
    public void invalidLoginTest_DataDriven(String email, String password, String expectedMessage) {
        loginPage()
                .goToURL()
                .loginToURL(email, password)
                .verifyLoginUserName(expectedMessage);
    }
}
