package io.github.logeshlodi.extentreports.reports.cricket;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.model.Log;
import com.aventstack.extentreports.model.NamedAttribute;

/**
 * Worked example, step 3: run the cricket test run and check the Extent report it wrote.
 *
 * <p>The report is meant to show one red entry: the scorer wrote 84.0 for Kabir Nair, but 31 x 100 / 37
 * is 83.8. These tests pass because the report caught that mistake, which keeps the build green.
 * Open target/extent-reports/examples/00-cricket-test-run.html to see it.
 */
public class CricketTestRunTest {

    private static final Path SCORER_CARD = Path.of("src", "test", "resources", "cricket", "scorer-card.csv");
    private static final Path REPORT = Path.of("target", "extent-reports", "examples", "00-cricket-test-run.html");

    private ExtentReports extent;

    @BeforeClass(alwaysRun = true)
    public void runTheChecks() throws IOException {
        extent = CricketTestRun.write(REPORT, ScorerCard.read(SCORER_CARD));
    }

    private List<com.aventstack.extentreports.model.Test> entries() {
        return extent.getReport().getTestList();
    }

    private com.aventstack.extentreports.model.Test entry(String name) {
        return entries().stream().filter(test -> test.getName().equals(name)).findFirst().orElseThrow();
    }

    @Test(groups = {"local", "smoke"}, description = "0i. Every check is one entry in the report")
    public void everyCheckIsInTheReport() throws IOException {
        assertThat(entries()).extracting(com.aventstack.extentreports.model.Test::getName).containsExactly(
                "Score after 32 overs", "Over 33: Sanjay Pillai, six balls", "A single swaps the strike",
                "The end of an over swaps the strike", "Strike rate: Arjun Mehta", "Strike rate: Dev Sharma",
                "Strike rate: Nikhil Joshi", "Strike rate: Rohan Iyer", "Strike rate: Kabir Nair",
                "Review: ball-tracking");
        assertThat(Files.readString(REPORT)).contains("Chennai Chargers v Mumbai Mavericks: scorecard checks");
    }

    @Test(groups = {"local", "smoke"}, description = "0j. 8 passed, 1 failed (the scorer's mistake), 1 skipped")
    public void theScorersMistakeIsTheOnlyFailure() {
        assertThat(extent.getStats().getParent())
                .containsEntry(Status.PASS, 8L)
                .containsEntry(Status.FAIL, 1L)
                .containsEntry(Status.SKIP, 1L);
        assertThat(entries()).filteredOn(test -> test.getStatus() == Status.FAIL)
                .extracting(com.aventstack.extentreports.model.Test::getName)
                .containsExactly("Strike rate: Kabir Nair");
    }

    @Test(groups = {"local", "batting"}, description = "0k. The failure shows its steps and its reason")
    public void theFailureShowsItsStepsAndReason() {
        List<String> lines = entry("Strike rate: Kabir Nair").getLogs().stream().map(Log::getDetails).toList();

        assertThat(lines.get(0)).isEqualTo("Read the row: 31 runs off 37 balls, scorer wrote 84.0");
        assertThat(lines.get(1)).isEqualTo("Work it out: 31 x 100 / 37 = 83.8");
        assertThat(lines.get(2)).isEqualTo("Scorer wrote 84.0, but 31 x 100 / 37 = 83.8");
    }

    @Test(groups = {"local", "bowling"}, description = "0l. The over is one child node per ball")
    public void theOverIsOneNodePerBall() {
        assertThat(entry("Over 33: Sanjay Pillai, six balls").getChildren())
                .extracting(com.aventstack.extentreports.model.Test::getName)
                .containsExactly("Ball 32.1: 4 to Rohan Iyer", "Ball 32.2: 1 to Rohan Iyer", "Ball 32.3: 0 to Kabir Nair",
                        "Ball 32.4: 6 to Kabir Nair", "Ball 32.5: 2 to Kabir Nair", "Ball 32.6: 1 to Kabir Nair");
    }

    @Test(groups = {"local", "smoke"}, description = "0m. Categories, authors and devices fill the report's filters")
    public void tagsFillTheFilters() throws IOException {
        assertThat(namesOf("category")).containsExactlyInAnyOrder("smoke", "batting", "bowling");
        assertThat(namesOf("author")).containsExactlyInAnyOrder(CricketTestRun.AUTHOR, CricketTestRun.SECOND_AUTHOR);
        assertThat(namesOf("device")).containsExactlyInAnyOrder(CricketTestRun.STADIUM_SCREEN, CricketTestRun.SCORING_APP);
        assertThat(Files.readString(REPORT)).contains("bowling", CricketTestRun.SECOND_AUTHOR, CricketTestRun.SCORING_APP);
    }

    /** Every category, author or device name used by any entry. */
    private List<String> namesOf(String tag) {
        return entries().stream()
                .flatMap(test -> switch (tag) {
                    case "category" -> test.getCategorySet().stream();
                    case "author" -> test.getAuthorSet().stream();
                    default -> test.getDeviceSet().stream();
                })
                .map(NamedAttribute::getName)
                .collect(Collectors.toCollection(TreeSet::new))
                .stream().toList();
    }
}
