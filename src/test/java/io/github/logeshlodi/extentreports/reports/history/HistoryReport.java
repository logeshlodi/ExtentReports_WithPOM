package io.github.logeshlodi.extentreports.reports.history;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import io.github.logeshlodi.extentreports.reports.history.RunHistory.Outcome;
import io.github.logeshlodi.extentreports.reports.history.RunHistory.Run;
import io.github.logeshlodi.extentreports.reports.history.RunHistory.TestResult;

/**
 * Writes one ExtentReports page from a {@link RunHistory}: a summary test with the trend, flaky tests,
 * new failures and the slowest tests, then one test per run with a node per result.
 * The report is built after the runs, from their files, so the tests themselves never depend on it.
 */
public final class HistoryReport {

    private HistoryReport() {
    }

    public static void write(RunHistory history, Path file) {
        ExtentSparkReporter spark = new ExtentSparkReporter(file.toFile());
        spark.config().setDocumentTitle("Nightly run history");
        spark.config().setReportName("Last " + history.runs().size() + " runs");
        spark.config().setTheme(Theme.STANDARD);
        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Source", "JUnit XML results");

        ExtentTest summary = extent.createTest("Summary", "Trend, flaky tests, new failures and slowest tests");
        summary.assignCategory("history");
        summary.info(MarkupHelper.createTable(trendTable(history)));
        Status summaryStatus = history.newFailures().isEmpty() ? Status.PASS : Status.FAIL;
        summary.log(summaryStatus, "New failures in the latest run: " + list(history.newFailures()));
        if (!history.flakyTests().isEmpty()) {
            summary.warning(MarkupHelper.createLabel("Flaky: " + list(history.flakyTests()), ExtentColor.AMBER));
        }
        List<String> slow = new ArrayList<>();
        for (Map.Entry<String, Double> entry : history.slowest(3)) {
            slow.add(entry.getKey() + " " + String.format(Locale.ROOT, "%.1f s", entry.getValue()));
        }
        summary.info("Slowest on average: " + String.join(", ", slow));

        for (Run run : history.runs()) {
            ExtentTest runTest = extent.createTest(run.name(), run.timestamp()).assignCategory("run");
            for (TestResult result : run.results()) {
                ExtentTest node = runTest.createNode(result.id());
                String detail = String.format(Locale.ROOT, "%.1f s", result.seconds())
                        + (result.message().isEmpty() ? "" : ": " + result.message());
                switch (result.outcome()) {
                    case PASSED -> node.pass(detail);
                    case FAILED -> node.fail(detail);
                    case SKIPPED -> node.skip(detail);
                }
            }
        }
        extent.flush();
    }

    private static String[][] trendTable(RunHistory history) {
        String[][] table = new String[history.runs().size() + 1][];
        table[0] = new String[] {"Run", "Passed", "Failed", "Skipped", "Pass rate"};
        int row = 1;
        for (Run run : history.runs()) {
            table[row++] = new String[] {run.name(), String.valueOf(run.count(Outcome.PASSED)),
                    String.valueOf(run.count(Outcome.FAILED)), String.valueOf(run.count(Outcome.SKIPPED)),
                    String.format(Locale.ROOT, "%.0f%%", run.passRate())};
        }
        return table;
    }

    private static String list(List<String> ids) {
        return ids.isEmpty() ? "none" : String.join(", ", ids);
    }
}
