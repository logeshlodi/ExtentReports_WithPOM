package io.github.logeshlodi.extentreports.reports.history;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.github.logeshlodi.extentreports.reports.history.RunHistory.Outcome;

/**
 * Lesson 19: a run history from JUnit XML files, the way dashboards such as Ortoni Report, Reporter Engine
 * and Allure's history show trends, flaky tests and slow tests. No browser: the three runs are made-up
 * result files in src/test/resources/run-history.
 */
public class RunHistoryTest {

    private static final Path RESULTS = Path.of("src", "test", "resources", "run-history");
    private static final Path REPORT = Path.of("target", "extent-reports", "examples", "19-run-history.html");

    private RunHistory history;

    @BeforeClass(alwaysRun = true)
    public void read() throws IOException {
        history = RunHistory.read(List.of(RESULTS.resolve("run-1.xml"), RESULTS.resolve("run-2.xml"),
                RESULTS.resolve("run-3.xml")));
    }

    @Test(groups = "local", description = "19a. Read every run, oldest first")
    public void readsEveryRun() {
        assertThat(history.runs()).extracting(RunHistory.Run::name).containsExactly("run-1", "run-2", "run-3");
        assertThat(history.latest().timestamp()).isEqualTo("2026-12-28T02:00:00");
        assertThat(history.latest().count(Outcome.FAILED)).isEqualTo(2);
    }

    @Test(groups = "local", description = "19b. Pass rate per run leaves skipped tests out")
    public void passRateLeavesSkippedOut() {
        assertThat(history.runs().get(0).passRate()).isCloseTo(83.3, within(0.1));
        assertThat(history.runs().get(1).passRate()).isEqualTo(100.0);
        assertThat(history.runs().get(2).passRate()).isCloseTo(66.7, within(0.1));
    }

    @Test(groups = "local", description = "19c. A test that flips between pass and fail is flaky")
    public void findsTheFlakyTest() {
        assertThat(history.flakyTests()).containsExactly("CheckoutTests.payByCard");
    }

    @Test(groups = "local", description = "19d. A test that always passed and now fails is a new failure")
    public void findsTheNewFailure() {
        assertThat(history.newFailures()).containsExactly("LoginTests.invalidPassword");
    }

    @Test(groups = "local", description = "19e. Slowest tests by average time")
    public void ranksTheSlowestTests() {
        var slowest = history.slowest(2);
        assertThat(slowest.get(0).getKey()).isEqualTo("CheckoutTests.payByCard");
        assertThat(slowest.get(0).getValue()).isCloseTo(9.1, within(0.01));
        assertThat(slowest.get(1).getKey()).isEqualTo("CheckoutTests.applyCoupon");
    }

    @Test(groups = "local", description = "19f. One ExtentReports page with the trend and every run")
    public void writesTheHistoryReport() throws IOException {
        HistoryReport.write(history, REPORT);

        String html = Files.readString(REPORT);
        assertThat(html).contains("Nightly run history", "Summary", "run-3",
                "CheckoutTests.payByCard", "Flaky: CheckoutTests.payByCard",
                "New failures in the latest run: LoginTests.invalidPassword", "Timed out waiting for the payment iframe");
    }
}
