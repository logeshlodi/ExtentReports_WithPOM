package io.github.logeshlodi.extentreports.reports.cricket;

import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

/**
 * Worked example, step 2: the rules of an over. Sanjay Pillai bowls over 33 to Chennai Chargers,
 * 182 for 3: 4, 1, 0, 6, 2, 1. The TestNG groups say which part of the game each test is about
 * (smoke, batting, bowling), the same words the report uses as categories.
 */
public class InningsTest {

    @Test(groups = {"local", "smoke"}, description = "0d. Before the over: CHE 182/3 after 32.0 overs")
    public void scoreBeforeTheOver() {
        Innings innings = CricketTestRun.chennaiAfter32Overs();

        assertThat(innings.score()).isEqualTo("CHE 182/3");
        assertThat(innings.overs()).isEqualTo("32.0");
        assertThat(innings.striker()).isEqualTo("Rohan Iyer");
    }

    @Test(groups = {"local", "bowling"}, description = "0e. Six balls make an over: 14 runs, CHE 196/3 after 33.0")
    public void sixBallsMakeAnOver() {
        Innings innings = CricketTestRun.chennaiAfter32Overs();
        innings.bowl(4).bowl(1).bowl(0).bowl(6).bowl(2).bowl(1);

        // Soft assertions report every wrong value at once, not just the first.
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(innings.score()).isEqualTo("CHE 196/3");
        softly.assertThat(innings.overs()).isEqualTo("33.0");
        softly.assertThat(innings.runsOf("Rohan Iyer")).as("Iyer's runs").isEqualTo(69);
        softly.assertThat(innings.ballsOf("Rohan Iyer")).as("Iyer's balls").isEqualTo(60);
        softly.assertThat(innings.runsOf("Kabir Nair")).as("Nair's runs").isEqualTo(40);
        softly.assertThat(innings.ballsOf("Kabir Nair")).as("Nair's balls").isEqualTo(41);
        softly.assertAll();
    }

    @Test(groups = {"local", "batting"}, description = "0f. An odd number of runs swaps the strike")
    public void aSingleSwapsTheStrike() {
        Innings innings = CricketTestRun.chennaiAfter32Overs();

        innings.bowl(4);
        assertThat(innings.striker()).as("after a FOUR").isEqualTo("Rohan Iyer");
        innings.bowl(1);
        assertThat(innings.striker()).as("after a single").isEqualTo("Kabir Nair");
    }

    @Test(groups = {"local", "batting"}, description = "0g. The end of an over swaps the strike")
    public void theEndOfAnOverSwapsTheStrike() {
        Innings innings = CricketTestRun.chennaiAfter32Overs();
        innings.bowl(4).bowl(1).bowl(0).bowl(6).bowl(2);
        assertThat(innings.striker()).as("before the last ball").isEqualTo("Kabir Nair");

        // A single off the last ball swaps the ends, and the end of the over swaps them back.
        innings.bowl(1);
        assertThat(innings.striker()).as("first ball of over 34").isEqualTo("Kabir Nair");
    }

    @Test(groups = {"local", "bowling"}, expectedExceptions = IllegalArgumentException.class,
            description = "0h. Negative runs off a ball are refused")
    public void negativeRunsAreRefused() {
        CricketTestRun.chennaiAfter32Overs().bowl(-1);
    }
}
