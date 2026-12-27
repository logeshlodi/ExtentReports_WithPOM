package io.github.logeshlodi.extentreports.reports.examples;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.GherkinKeyword;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.JsonFormatter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.aventstack.extentreports.reporter.configuration.ViewName;

/**
 * ExtentReports 5 features, one per test, with no browser. Each test writes its own small report
 * to target/extent-reports/examples/, so you can open it and see exactly what that feature does.
 *
 * <p>Read them in order: 1 basics, 2 statuses, 3 nodes, 4 tags, 5 markup, 6 exceptions,
 * 7 media, 8 BDD keywords, 9 views and theme, 10 config file, 11 filtered reporter,
 * 12 JSON archive and merging runs, 13 keep only the last retry.
 */
public class ExtentReportsFeaturesTest {

    private static final Path REPORT_DIR = Path.of("target", "extent-reports", "examples");

    /** A fresh ExtentReports with one Spark reporter, writing to examples/name.html. */
    private static ExtentReports newReport(String name) {
        ExtentReports extent = new ExtentReports();
        extent.attachReporter(new ExtentSparkReporter(REPORT_DIR.resolve(name + ".html").toFile()));
        return extent;
    }

    private static String readReport(String name) throws IOException {
        return Files.readString(REPORT_DIR.resolve(name + ".html"));
    }

    @Test(groups = "local", description = "1. Create a report, a test, log steps and flush")
    public void basics() throws IOException {
        ExtentReports extent = newReport("01-basics");
        ExtentTest test = extent.createTest("Open the login page", "The smallest possible report");
        test.info("Opened the page");
        test.pass("Title is correct");
        // Nothing is written until flush(). Call it once at the end of the run.
        extent.flush();

        assertThat(readReport("01-basics")).contains("Open the login page", "Title is correct");
    }

    @Test(groups = "local", description = "2. Every Status, and how the worst one wins")
    public void statuses() {
        ExtentReports extent = newReport("02-statuses");
        ExtentTest test = extent.createTest("All statuses");
        test.info("INFO does not change the result");
        test.pass("PASS");
        test.skip("SKIP");
        test.warning("WARNING");
        test.fail("FAIL");
        extent.flush();

        // The test takes the most severe status logged: FAIL > SKIP > WARNING > PASS > INFO.
        assertThat(test.getStatus()).isEqualTo(Status.FAIL);
        assertThat(extent.getStats().getParent()).containsEntry(Status.FAIL, 1L);
    }

    @Test(groups = "local", description = "3. Nodes: steps inside a test")
    public void nodes() {
        ExtentReports extent = newReport("03-nodes");
        ExtentTest checkout = extent.createTest("Checkout");
        checkout.createNode("Add item to cart").pass("1 item added");
        checkout.createNode("Pay").pass("Card accepted");
        ExtentTest receipt = checkout.createNode("Receipt");
        receipt.createNode("Email sent").pass("Inbox has the receipt");
        extent.flush();

        assertThat(checkout.getModel().getChildren()).hasSize(3);
        assertThat(receipt.getModel().getChildren()).hasSize(1);
    }

    @Test(groups = "local", description = "4. Categories, authors and devices for the report's filters")
    public void tags() throws IOException {
        ExtentReports extent = newReport("04-tags");
        extent.createTest("Login works")
                .assignCategory("smoke", "login")
                .assignAuthor("Logesh")
                .assignDevice("chrome")
                .pass("ok");
        extent.flush();

        // Each tag gets its own page in the Spark report (Tags, Author, Device).
        assertThat(readReport("04-tags")).contains("smoke", "login", "Logesh", "chrome");
    }

    @Test(groups = "local", description = "5. Markup: labels, code blocks, JSON, tables and lists")
    public void markup() throws IOException {
        ExtentReports extent = newReport("05-markup");
        ExtentTest test = extent.createTest("Markup");
        test.info(MarkupHelper.createLabel("Order placed", ExtentColor.GREEN));
        test.info(MarkupHelper.createCodeBlock("{\"orderId\": 42, \"status\": \"NEW\"}", CodeLanguage.JSON));
        test.info(MarkupHelper.createJsonCodeBlock(Map.of("user", "learner", "roles", List.of("admin"))));
        test.info(MarkupHelper.createTable(new String[][] {
                {"Field", "Expected", "Actual"},
                {"status", "200", "200"}}));
        test.info(MarkupHelper.createOrderedList(List.of("Open page", "Log in", "Log out")));
        test.info(MarkupHelper.createUnorderedList(Map.of("browser", "chrome", "os", "linux")));
        extent.flush();

        assertThat(readReport("05-markup")).contains("Order placed", "orderId", "Expected", "Log out");
    }

    @Test(groups = "local", description = "6. Exceptions are shown with their stack trace and grouped on the Exception page")
    public void exceptions() throws IOException {
        ExtentReports extent = newReport("06-exceptions");
        ExtentTest test = extent.createTest("Exception");
        test.fail(new IllegalStateException("Cart total is 0"));
        extent.flush();

        assertThat(readReport("06-exceptions")).contains("IllegalStateException", "Cart total is 0");
    }

    @Test(groups = "local", description = "7. Media: a base64 screenshot embedded in the report")
    public void media() throws IOException {
        ExtentReports extent = newReport("07-media");
        // A 1x1 PNG. In a UI test this comes from ((TakesScreenshot) driver).getScreenshotAs(BASE64).
        String screenshotBase64 = Base64.getEncoder().encodeToString(onePixelPng());
        extent.createTest("Screenshot")
                .fail("Button missing", MediaEntityBuilder.createScreenCaptureFromBase64String(screenshotBase64, "page").build());
        extent.flush();

        // Base64 keeps the report one portable file. File paths keep it small but must travel with it.
        assertThat(readReport("07-media")).contains(screenshotBase64);
    }

    @Test(groups = "local", description = "8. BDD: Feature, Scenario and Given/When/Then nodes")
    public void bddKeywords() throws Exception {
        ExtentReports extent = newReport("08-bdd");
        ExtentTest feature = extent.createTest(new GherkinKeyword("Feature"), "Login");
        ExtentTest scenario = feature.createNode(new GherkinKeyword("Scenario"), "Valid user logs in");
        scenario.createNode(new GherkinKeyword("Given"), "the login page is open").pass("");
        scenario.createNode(new GherkinKeyword("When"), "the user enters valid details").pass("");
        scenario.createNode(new GherkinKeyword("Then"), "the dashboard is shown").pass("");
        extent.flush();

        assertThat(scenario.getModel().getChildren()).hasSize(3);
        assertThat(feature.getModel().getBddType().getSimpleName()).isEqualTo("Feature");
    }

    @Test(groups = "local", description = "9. Spark views, order, theme and system info")
    public void viewsAndTheme() throws IOException {
        ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_DIR.resolve("09-views.html").toFile())
                .viewConfigurer().viewOrder()
                .as(new ViewName[] {ViewName.DASHBOARD, ViewName.TEST, ViewName.EXCEPTION})
                .apply();
        spark.config().setTheme(Theme.DARK);
        spark.config().setReportName("Only three views, dashboard first");

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Environment", "practice");
        extent.createTest("A test").pass("ok");
        extent.flush();

        assertThat(readReport("09-views")).contains("Only three views, dashboard first", "practice");
    }

    @Test(groups = "local", description = "10. Spark settings loaded from an XML file")
    public void configFromXmlFile() throws IOException {
        ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_DIR.resolve("10-xml-config.html").toFile());
        spark.loadXMLConfig(Path.of("src/test/resources/extent/spark-config.xml").toFile());

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.createTest("A test").pass("ok");
        extent.flush();

        assertThat(readReport("10-xml-config")).contains("Spark settings from spark-config.xml");
    }

    @Test(groups = "local", description = "11. Two reporters: everything, and a failures-only report")
    public void filteredReporter() throws IOException {
        ExtentSparkReporter allTestsReporter = new ExtentSparkReporter(REPORT_DIR.resolve("11-all.html").toFile());
        ExtentSparkReporter failuresOnly = new ExtentSparkReporter(REPORT_DIR.resolve("11-failures-only.html").toFile())
                .filter().statusFilter().as(new Status[] {Status.FAIL}).apply();

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(allTestsReporter, failuresOnly);
        extent.createTest("Passing test").pass("ok");
        extent.createTest("Failing test").fail("broken");
        extent.flush();

        assertThat(readReport("11-all")).contains("Passing test", "Failing test");
        assertThat(readReport("11-failures-only")).contains("Failing test").doesNotContain("Passing test");
    }

    @Test(groups = "local", description = "12. JSON archive: save a run, then merge it into the next report")
    public void jsonArchiveAndMerge() throws IOException {
        Path jsonArchive = REPORT_DIR.resolve("12-run1.json");

        ExtentReports firstRun = new ExtentReports();
        firstRun.attachReporter(new JsonFormatter(jsonArchive.toFile()));
        firstRun.createTest("Test from run 1").pass("ok");
        firstRun.flush();

        // A later run (another job, machine or shard) loads it and adds its own tests.
        ExtentReports merged = newReport("12-merged");
        merged.createDomainFromJsonArchive(jsonArchive.toFile());
        merged.createTest("Test from run 2").pass("ok");
        merged.flush();

        assertThat(jsonArchive).exists();
        assertThat(readReport("12-merged")).contains("Test from run 1", "Test from run 2");
    }

    @Test(groups = "local", description = "13. keepLastRetryOnly: a retried test appears once, with its last result")
    public void keepLastRetryOnly() {
        ExtentReports extent = newReport("13-retry");
        extent.keepLastRetryOnly(true);
        extent.createTest("Flaky test").fail("first attempt");
        extent.createTest("Flaky test").pass("second attempt");
        extent.flush();

        assertThat(extent.getReport().getTestList()).hasSize(1);
        assertThat(extent.getReport().getTestList().get(0).getStatus()).isEqualTo(Status.PASS);
    }

    private static byte[] onePixelPng() {
        return Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=");
    }
}
