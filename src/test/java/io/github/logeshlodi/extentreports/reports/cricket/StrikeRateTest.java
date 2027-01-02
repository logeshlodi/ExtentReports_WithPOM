package io.github.logeshlodi.extentreports.reports.cricket;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Worked example, step 1: test the rule before you report on it. The strike rate of every batter on
 * the correct batting card ({@code src/test/resources/cricket/batting-card.csv}), plus two edge cases a
 * scorer knows. No browser and no report: TestNG runs it in milliseconds.
 */
public class StrikeRateTest {

    private static final Path BATTING_CARD = Path.of("src", "test", "resources", "cricket", "batting-card.csv");

    /** One row per batter: the test below runs once for each, with the values in its name. */
    @DataProvider(name = "battingCard")
    public Object[][] battingCard() throws IOException {
        return ScorerCard.read(BATTING_CARD).stream()
                .map(line -> new Object[] {line.batter(), line.runs(), line.balls(), line.strikeRate()})
                .toArray(Object[][]::new);
    }

    @Test(groups = {"local", "batting"}, dataProvider = "battingCard",
            description = "0a. Strike rate is runs x 100 / balls, to one decimal place")
    public void matchesTheBattingCard(String batter, int runs, int balls, String strikeRate) {
        assertThat(StrikeRate.of(runs, balls)).as(batter).hasToString(strikeRate);
    }

    @Test(groups = {"local", "batting"}, description = "0b. No balls faced: 0.0, not a division by zero")
    public void noBallsFacedIsZero() {
        assertThat(StrikeRate.of(0, 0)).hasToString("0.0");
    }

    @Test(groups = {"local", "batting"}, expectedExceptions = IllegalArgumentException.class,
            description = "0c. Negative runs are refused")
    public void negativeRunsAreRefused() {
        StrikeRate.of(-1, 10);
    }
}
