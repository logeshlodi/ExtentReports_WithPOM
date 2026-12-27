package io.github.logeshlodi.extentreports.tests;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import io.github.logeshlodi.extentreports.driver.DriverFactory;
import io.github.logeshlodi.extentreports.listeners.TestListener;
import io.github.logeshlodi.extentreports.logs.LogUtils;
import io.github.logeshlodi.extentreports.pages.SauceDemoLoginPage;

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
 *   <li>No per-test state in fields: TestNG uses one instance of the class for all its methods
 *       and data rows, so fields are shared between threads. See {@link #loginPage()}.</li>
 * </ul>
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    public WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    /**
     * A login page object for this thread's browser. A method, not a field: with a parallel
     * data provider, one test-class instance runs several rows at once, so a field set in
     * {@code @BeforeMethod} would be overwritten by another thread mid-test.
     */
    protected SauceDemoLoginPage loginPage() {
        return new SauceDemoLoginPage(getDriver());
    }

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        LogUtils.info("Test is starting: opening the browser.");
        DriverFactory.start();
    }

    @AfterMethod(alwaysRun = true)
    public void quitBrowser() {
        LogUtils.info("Test is ending: closing the browser.");
        DriverFactory.quit();
    }
}
