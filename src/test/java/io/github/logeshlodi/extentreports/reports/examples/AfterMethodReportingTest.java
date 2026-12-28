package io.github.logeshlodi.extentreports.reports.examples;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/**
 * Restored from the old version (the 2022 {@code feature-9} branch): the "classic" way to
 * write an Extent report, with no listener at all. The test class itself
 *
 * <ol>
 *   <li>creates the report and adds system info in {@code @BeforeClass},</li>
 *   <li>starts one report entry per test in {@code @BeforeMethod},</li>
 *   <li>reads the TestNG result in {@code @AfterMethod} and logs PASS, FAIL or SKIP,</li>
 *   <li>writes the file once in {@code @AfterClass} with {@code flush()}.</li>
 * </ol>
 *
 * <p>The rest of this repo does the same job with {@code listeners.TestListener} and
 * {@code reports.ExtentTestManager}, so every test class gets a report without any of this
 * code. This class shows what the listener saves you from, and is the pattern you still meet
 * in older frameworks. The old version used the ExtentReports 2 API
 * ({@code com.relevantcodes.extentreports}: {@code startTest}, {@code LogStatus},
 * {@code endTest}, {@code loadConfig}); ExtentReports 5 uses {@code createTest},
 * {@code Status} and {@code loadXMLConfig}, and has no {@code endTest}.
 *
 * <p>{@link #failTest()} fails on purpose, so it is in its own group and the normal run leaves
 * it out. Run it with {@code ./mvnw test -Dgroups=learning-failures
 * -Dtest=AfterMethodReportingTest} and open target/extent-reports/examples/after-method.html
 * to see the red entry and its stack trace.
 *
 * <p>Report: target/extent-reports/examples/after-method.html
 */
public class AfterMethodReportingTest {

    private static final Path REPORT = Path.of("target", "extent-reports", "examples", "after-method.html");

    private ExtentReports extent;
    private ExtentTest test;
    private boolean skipTestRan;

    @BeforeClass(alwaysRun = true)
    public void startReport() throws IOException {
        ExtentSparkReporter spark = new ExtentSparkReporter(REPORT.toFile());
        // Report settings from an XML file, like the old extent-config.xml.
        spark.loadXMLConfig(Path.of("src/test/resources/extent/spark-config.xml").toFile());
        spark.config().setReportName("Reporting from @AfterMethod, no listener");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        // System info appears on the report's dashboard.
        extent.setSystemInfo("Host Name", "Practice machine");
        extent.setSystemInfo("Environment", "Automation Testing");
        extent.setSystemInfo("User Name", System.getProperty("user.name", "tester"));
    }

    @BeforeMethod(alwaysRun = true)
    public void startEntry(Method method) {
        Test annotation = method.getAnnotation(Test.class);
        test = extent.createTest(method.getName(), annotation.description());
    }

    @Test(groups = "local", description = "A passing test logs PASS")
    public void passTest() {
        Assert.assertTrue(true);
        test.pass("Test Case Passed is passTest");
    }

    @Test(groups = "local", description = "SkipException: TestNG reports the test as skipped")
    public void skipTest() {
        throw new SkipException("Skipping - This is not ready for testing");
    }

    @Test(groups = "learning-failures", description = "Fails on purpose to show a FAIL entry")
    public void failTest() {
        String currentTitle = "Practice page";
        Assert.assertEquals(currentTitle, "NoTitle");
    }

    /** Turns the TestNG result into a report status: the job a listener normally does. */
    @AfterMethod(alwaysRun = true)
    public void getResult(ITestResult result) {
        switch (result.getStatus()) {
            case ITestResult.FAILURE -> {
                test.fail("Test Case Failed is " + result.getName());
                test.fail(result.getThrowable());
            }
            case ITestResult.SKIP -> {
                skipTestRan = true;
                test.skip("Test Case Skipped is " + result.getName()
                        + ": " + result.getThrowable().getMessage());
            }
            default -> test.pass("Finished " + result.getName());
        }
    }

    @AfterClass(alwaysRun = true)
    public void endReport() throws IOException {
        // Nothing is written until flush(); call it once, at the end.
        extent.flush();

        String html = Files.readString(REPORT);
        assertThat(html).contains("Reporting from @AfterMethod, no listener", "Automation Testing", "passTest");
        // suites/all.xml leaves skipTest out (a skip makes TestNG's command line exit with code 2).
        if (skipTestRan) {
            assertThat(html).contains("skipTest", "Skipping - This is not ready for testing");
        }
    }
}
