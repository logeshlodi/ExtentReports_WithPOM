package io.github.logeshlodi.extentreports.reports.cricket;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A batter's strike rate: runs scored for every 100 balls faced, rounded to one decimal place,
 * as a scorecard shows it. 64 runs off 58 balls is a strike rate of 110.3.
 *
 * <p>Plain Java with no browser and no report, so its test runs in milliseconds. Test a rule like
 * this on its own first; the report only shows what the checks found.
 */
public final class StrikeRate {

    private StrikeRate() {
    }

    /** Runs per 100 balls, one decimal place, halves rounded up (52 off 61 is 85.2). */
    public static BigDecimal of(int runs, int balls) {
        if (runs < 0 || balls < 0) {
            throw new IllegalArgumentException("Runs and balls cannot be negative: " + runs + " off " + balls);
        }
        if (balls == 0) {
            // A batter who has not faced a ball yet has no strike rate; scorecards show 0.0.
            return BigDecimal.ZERO.setScale(1);
        }
        return BigDecimal.valueOf(runs * 100L).divide(BigDecimal.valueOf(balls), 1, RoundingMode.HALF_UP);
    }
}
