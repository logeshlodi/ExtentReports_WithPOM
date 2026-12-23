package listeners;

import java.util.Arrays;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;

import driver.DriverFactory;
import extentreports.ExtentManager;
import extentreports.ExtentTestManager;
import logs.Log;

/**
 * Writes every test into the Extent report: one entry per test, PASS/FAIL/SKIP status,
 * the failure with a screenshot, categories from TestNG groups and the browser as device.
 *
 * <p>Tests no longer call startTest() themselves; the listener does it, so a new test gets
 * reporting for free. It is attached with {@code @Listeners} on tests.BaseTest.
 *
 * <p>Note: Maven runs TestNG through the JUnit Platform, which first does "dry runs" to discover
 * tests. TestNG still calls listeners then, so each method returns early in a dry run.
 */
public class TestListener implements ITestListener {

    private static boolean isDryRun() {
        return Boolean.getBoolean("testng.mode.dryrun");
    }

    @Override
    public void onStart(ITestContext context) {
        if (!isDryRun()) {
            Log.info("Starting <test> " + context.getName());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        if (isDryRun()) {
            return;
        }
        Log.info("Finished <test> " + context.getName() + ", report: " + ExtentManager.reportPath().toAbsolutePath());
        // Writes the HTML. Safe to call more than once; each call rewrites the file.
        ExtentManager.getExtentReports().flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        if (isDryRun()) {
            return;
        }
        String name = result.getMethod().getMethodName();
        if (result.getParameters().length > 0) {
            // Data-driven rows get their values in the name, so each row is told apart in the report.
            name += " " + Arrays.toString(result.getParameters());
        }
        Log.info(name + " is starting.");
        String description = result.getMethod().getDescription();
        ExtentTest test = ExtentTestManager.startTest(name, description == null ? "" : description);
        test.assignCategory(result.getTestClass().getRealClass().getSimpleName());
        Arrays.stream(result.getMethod().getGroups()).forEach(test::assignCategory);
        test.assignDevice(DriverFactory.browserName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (isDryRun()) {
            return;
        }
        Log.info(result.getName() + " passed.");
        current(result).pass("Test passed");
        ExtentTestManager.endTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (isDryRun()) {
            return;
        }
        Log.error(result.getName() + " failed.", result.getThrowable());
        logWithScreenshot(current(result), Status.FAIL, result.getThrowable());
        ExtentTestManager.endTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (isDryRun()) {
            return;
        }
        ExtentTest test = current(result);
        if (result.wasRetried()) {
            // TestNG reports the failed attempt of a retried test as skipped.
            Log.warn(result.getName() + " failed and will be retried.");
            test.assignCategory("retried");
            logWithScreenshot(test, Status.SKIP, result.getThrowable());
        } else {
            Log.info(result.getName() + " was skipped.");
            test.skip(result.getThrowable() == null ? new Throwable("Skipped") : result.getThrowable());
        }
        ExtentTestManager.endTest();
    }

    /** A skip before onTestStart (for example a failed @BeforeMethod) still gets an entry. */
    private static ExtentTest current(ITestResult result) {
        ExtentTest test = ExtentTestManager.getTest();
        return test != null ? test : ExtentTestManager.startTest(result.getName(), "Did not start");
    }

    private static void logWithScreenshot(ExtentTest test, Status status, Throwable error) {
        WebDriver driver = DriverFactory.getDriver();
        Throwable cause = error == null ? new Throwable(status.toString()) : error;
        if (driver instanceof TakesScreenshot camera) {
            try {
                String base64 = camera.getScreenshotAs(OutputType.BASE64);
                test.log(status, cause, MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
                return;
            } catch (RuntimeException e) {
                Log.warn("No screenshot: " + e.getMessage());
            }
        }
        test.log(status, cause);
    }
}
