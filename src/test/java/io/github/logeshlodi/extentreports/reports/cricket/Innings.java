package io.github.logeshlodi.extentreports.reports.cricket;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One team's innings, ball by ball: the score, the overs and which batter is on strike.
 *
 * <p>Two cricket rules decide who faces the next ball: an odd number of runs (1, 3, 5) swaps the
 * batters' ends, and so does the end of every over of six balls. After a single off the last ball
 * of an over, both happen, so the same batter faces the first ball of the next over.
 * Extras, wickets and no-balls are left out to keep the example small.
 */
public final class Innings {

    public static final int BALLS_PER_OVER = 6;

    private final String team;
    private final Map<String, Batting> card = new LinkedHashMap<>();
    private int runs;
    private final int wickets;
    private int balls;
    private String striker;
    private String nonStriker;

    /** A batter's runs and balls faced so far. */
    private static final class Batting {
        private int runs;
        private int balls;

        private Batting(int runs, int balls) {
            this.runs = runs;
            this.balls = balls;
        }
    }

    /** An innings in progress, for example "CHE", 182 for 3 after 32 completed overs. */
    public Innings(String team, int runs, int wickets, int completedOvers) {
        this.team = team;
        this.runs = runs;
        this.wickets = wickets;
        this.balls = completedOvers * BALLS_PER_OVER;
    }

    /** The two batters at the crease, the one on strike first, with their runs and balls so far. */
    public Innings atTheCrease(String onStrike, int strikerRuns, int strikerBalls,
            String atTheOtherEnd, int otherRuns, int otherBalls) {
        card.put(onStrike, new Batting(strikerRuns, strikerBalls));
        card.put(atTheOtherEnd, new Batting(otherRuns, otherBalls));
        striker = onStrike;
        nonStriker = atTheOtherEnd;
        return this;
    }

    /** One legal ball: the batter on strike scores {@code runsOffTheBat} (0 is a dot ball). */
    public Innings bowl(int runsOffTheBat) {
        if (runsOffTheBat < 0) {
            throw new IllegalArgumentException("Runs off a ball cannot be negative: " + runsOffTheBat);
        }
        Batting batting = card.get(striker);
        batting.runs += runsOffTheBat;
        batting.balls++;
        runs += runsOffTheBat;
        balls++;
        if (runsOffTheBat % 2 == 1) {
            swapStrike(); // the batters crossed an odd number of times
        }
        if (balls % BALLS_PER_OVER == 0) {
            swapStrike(); // end of the over: the next over is bowled from the other end
        }
        return this;
    }

    private void swapStrike() {
        String previousStriker = striker;
        striker = nonStriker;
        nonStriker = previousStriker;
    }

    /** The score as a scoreboard shows it, for example "CHE 182/3". */
    public String score() {
        return team + " " + runs + "/" + wickets;
    }

    /** Completed overs and balls, for example "32.1" after the first ball of the 33rd over. */
    public String overs() {
        return balls / BALLS_PER_OVER + "." + balls % BALLS_PER_OVER;
    }

    /** The name of the next ball, for example "32.6" for the last ball of the 33rd over. */
    public String nextBall() {
        return balls / BALLS_PER_OVER + "." + (balls % BALLS_PER_OVER + 1);
    }

    public String striker() {
        return striker;
    }

    public int runsOf(String batter) {
        return card.get(batter).runs;
    }

    public int ballsOf(String batter) {
        return card.get(batter).balls;
    }
}
