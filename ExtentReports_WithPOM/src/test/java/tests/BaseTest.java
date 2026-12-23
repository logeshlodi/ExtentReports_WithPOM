package tests;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import driver.DriverFactory;
import listeners.TestListener;
import logs.Log;
import pages.LoginPage;

/**
 * Parent of every test class: starts a fresh browser before each test and closes it after.
 *
 * <p>What changed and why:
 * <ul>
 *   <li>The old constructor opened and closed a Chrome window every time the class was created
 *       (TestListener extended BaseTest, so even the listener did it). Constructors now do nothing.</li>
 *   <li>One browser per test method (not per class) keeps tests independent and lets TestNG run them
 *       in parallel. The driver lives in DriverFactory's ThreadLocal.</li>
 *   <li>alwaysRun = true makes setup and teardown run even when groups filter the tests.</li>
 * </ul>
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    protected LoginPage loginPage;

    public WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    @BeforeMethod(alwaysRun = true)
    public void methodLevelSetup() {
        Log.info("Test is starting: opening the browser.");
        WebDriver driver = DriverFactory.start();
        loginPage = new LoginPage(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void teardown() {
        Log.info("Test is ending: closing the browser.");
        DriverFactory.quit();
    }
}
