package io.github.logeshlodi.extentreports.reports.cricket;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import io.github.logeshlodi.extentreports.logs.LogUtils;

/**
 * A small cricket test run that writes its own Extent report: the worked example for beginners.
 *
 * <p>The match: Chennai Chargers are chasing 251 against Mumbai Mavericks and are 182 for 3 after 32
 * overs. Rohan Iyer (64 off 58) is on strike, Kabir Nair (31 off 37) is at the other end, and Sanjay
 * Pillai bowls over 33: 4, 1, 0, 6, 2, 1.
 *
 * <p>Each check becomes one entry in the report, with
 * <ul>
 *   <li>a <b>category</b> (smoke, batting or bowling), an <b>author</b> and a <b>device</b>, which fill
 *       the report's filter pages;</li>
 *   <li>its <b>steps</b> as INFO lines, or as child nodes (one per ball of the over);</li>
 *   <li>a result: PASS, FAIL with the reason, or SKIP with the reason.</li>
 * </ul>
 *
 * <p>One failure is expected. The scorer's card ({@code scorer-card.csv}) says Kabir Nair's strike rate
 * is 84.0, but 31 x 100 / 37 is 83.8. The report shows that entry in red with its reason and steps.
 * The TestNG test that runs this class ({@link CricketTestRunTest}) passes, because it checks that the
 * report caught the mistake. So the build stays green, just as in {@code ExtentReportsFeaturesTest}.
 *
 * <p>In the browser tests the listener ({@code listeners.TestListener}) does the same job for every
 * test: it takes categories from TestNG groups, the device from the browser and adds a screenshot to
 * each failure. Here every line is written by hand, so you can see all of it in one file.
 */
public final class CricketTestRun {

    // Extent removes spaces from tag names ("QA team" becomes "QAteam"), so use one word or hyphens.
    public static final String AUTHOR = "Logesh";
    public static final String SECOND_AUTHOR = "qa-team";
    public static final String STADIUM_SCREEN = "stadium-screen";
    public static final String SCORING_APP = "scoring-app";

    private CricketTestRun() {
    }

    /** Runs every check, writes the report to {@code reportFile} and returns the report for more checks. */
    public static ExtentReports write(Path reportFile, List<ScorerCard.Line> scorerCard) {
        ExtentSparkReporter spark = new ExtentSparkReporter(reportFile.toFile());
        spark.config().setDocumentTitle("Cricket test run");
        spark.config().setReportName("Chennai Chargers v Mumbai Mavericks: scorecard checks");
        spark.config().setTheme(Theme.STANDARD);

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        // System info appears on the report's dashboard.
        extent.setSystemInfo("Match", "Chennai Chargers v Mumbai Mavericks");
        extent.setSystemInfo("Chase", "Chennai Chargers need 251 to win");

        scoreAfter32Overs(extent, scorerCard);
        over33(extent);
        aSingleSwapsTheStrike(extent);
        theEndOfAnOverSwapsTheStrike(extent);
        scorerCard.forEach(line -> strikeRateOnTheCard(extent, line));
        ballTrackingReview(extent);

        // Nothing is written to the HTML file until flush().
        extent.flush();
        LogUtils.info("Cricket test run report: " + reportFile.toAbsolutePath());
        return extent;
    }

    /** The innings as it stands before over 33. */
    static Innings chennaiAfter32Overs() {
        return new Innings("CHE", 182, 3, 32).atTheCrease("Rohan Iyer", 64, 58, "Kabir Nair", 31, 37);
    }

    private static void scoreAfter32Overs(ExtentReports extent, List<ScorerCard.Line> scorerCard) {
        ExtentTest test = extent.createTest("Score after 32 overs", "The score before Sanjay Pillai's over")
                .assignCategory("smoke").assignAuthor(AUTHOR).assignDevice(STADIUM_SCREEN);
        Innings innings = chennaiAfter32Overs();
        test.info("Read the score and the overs");
        // A log entry with a table: the batting card as the scorer wrote it.
        String[][] card = new String[scorerCard.size() + 1][];
        card[0] = new String[] {"Batter", "Runs", "Balls", "Strike rate"};
        for (int i = 0; i < scorerCard.size(); i++) {
            ScorerCard.Line line = scorerCard.get(i);
            card[i + 1] = new String[] {line.batter(), String.valueOf(line.runs()), String.valueOf(line.balls()),
                    line.strikeRate()};
        }
        test.info(MarkupHelper.createTable(card));
        check(test, innings.score() + " (" + innings.overs() + " ov)", "CHE 182/3 (32.0 ov)");
    }

    private static void over33(ExtentReports extent) {
        ExtentTest test = extent.createTest("Over 33: Sanjay Pillai, six balls", "4, 1, 0, 6, 2, 1 is 14 runs")
                .assignCategory("bowling").assignAuthor(AUTHOR).assignDevice(STADIUM_SCREEN);
        Innings innings = chennaiAfter32Overs();
        // Each ball is a child node: the steps of this test, one line each in the report.
        for (int runs : new int[] {4, 1, 0, 6, 2, 1}) {
            String batter = innings.striker();
            String ball = innings.nextBall();
            innings.bowl(runs);
            test.createNode("Ball " + ball + ": " + runs + " to " + batter)
                    .pass(innings.score() + ", " + batter + " " + innings.runsOf(batter)
                            + " off " + innings.ballsOf(batter));
        }
        check(test, innings.score() + " (" + innings.overs() + " ov)", "CHE 196/3 (33.0 ov)");
    }

    private static void aSingleSwapsTheStrike(ExtentReports extent) {
        ExtentTest test = extent.createTest("A single swaps the strike", "After a FOUR and a single, Nair faces")
                .assignCategory("batting").assignAuthor(SECOND_AUTHOR).assignDevice(SCORING_APP);
        Innings innings = chennaiAfter32Overs();
        test.info("Bowl a FOUR to Rohan Iyer, then a single");
        innings.bowl(4).bowl(1);
        check(test, innings.striker(), "Kabir Nair");
    }

    private static void theEndOfAnOverSwapsTheStrike(ExtentReports extent) {
        ExtentTest test = extent.createTest("The end of an over swaps the strike",
                        "A single off the last ball, then the over ends: Nair faces again")
                .assignCategory("batting").assignAuthor(SECOND_AUTHOR).assignDevice(SCORING_APP);
        Innings innings = chennaiAfter32Overs();
        test.info("Bowl the whole over: 4, 1, 0, 6, 2, 1");
        for (int runs : new int[] {4, 1, 0, 6, 2, 1}) {
            innings.bowl(runs);
        }
        check(test, innings.striker(), "Kabir Nair");
    }

    private static void strikeRateOnTheCard(ExtentReports extent, ScorerCard.Line line) {
        ExtentTest test = extent.createTest("Strike rate: " + line.batter(), "The card's strike rate matches the runs and balls")
                .assignCategory("batting").assignAuthor(AUTHOR).assignDevice(SCORING_APP);
        test.info("Read the row: " + line.runs() + " runs off " + line.balls() + " balls, scorer wrote " + line.strikeRate());
        BigDecimal worked = StrikeRate.of(line.runs(), line.balls());
        test.info("Work it out: " + line.runs() + " x 100 / " + line.balls() + " = " + worked);
        if (worked.toString().equals(line.strikeRate())) {
            test.pass("The card is right: " + worked);
        } else {
            // The reason, in words a reader understands without the code.
            String reason = "Scorer wrote " + line.strikeRate() + ", but " + line.runs() + " x 100 / "
                    + line.balls() + " = " + worked;
            LogUtils.warn("Cricket test run: " + line.batter() + ": " + reason);
            test.fail(reason);
            test.fail(MarkupHelper.createTable(new String[][] {
                    {"Field", "Expected", "Actual"},
                    {"Strike rate of " + line.batter(), worked.toString(), line.strikeRate()}}));
        }
    }

    private static void ballTrackingReview(ExtentReports extent) {
        ExtentTest test = extent.createTest("Review: ball-tracking", "Needs the ball-tracking feed")
                .assignCategory("bowling").assignAuthor(SECOND_AUTHOR).assignDevice(STADIUM_SCREEN);
        // A skip is not a failure: the check could not run, and the report says why.
        test.skip("No ball-tracking feed in this practice run");
    }

    /** PASS when the value is what we expect, otherwise FAIL with both values. */
    private static void check(ExtentTest test, String actual, String expected) {
        if (actual.equals(expected)) {
            test.pass(MarkupHelper.createLabel(actual, ExtentColor.GREEN));
        } else {
            test.fail("Expected " + expected + " but was " + actual);
        }
    }
}
