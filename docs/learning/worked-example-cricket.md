# Worked example: a cricket test run and its report

Your first Extent report, one step at a time, on something you already know how to read: a cricket
scorecard. About 30 minutes. No browser is needed. The teams and players are made up.

- **Test data:** [`src/test/resources/cricket/batting-card.csv`](../../src/test/resources/cricket/batting-card.csv)
  (the correct card) and [`scorer-card.csv`](../../src/test/resources/cricket/scorer-card.csv) (a card
  a scorer wrote by hand, with one mistake in it)
- **Code:** [`reports/cricket`](../../src/test/java/io/github/logeshlodi/extentreports/reports/cricket)
- **Run it all:** `./mvnw test -Dtest='io.github.logeshlodi.extentreports.reports.cricket.**'`
- **The report:** `target/extent-reports/examples/00-cricket-test-run.html` (open it in any browser)

## The match

Chennai Chargers are chasing 251 against Mumbai Mavericks. After 32 overs they are 182 for 3.
Rohan Iyer (64 off 58 balls) is on strike and Kabir Nair (31 off 37) is at the other end. Sanjay
Pillai bowls over 33: 4, 1, 0, 6, 2, 1.

The scorer has written a batting card for the five Chennai batters so far. Our test run checks the
card and the over, and writes every check into one Extent report. One check is meant to fail,
because the scorer made a mistake.

```mermaid
flowchart LR
  CSV[scorer-card.csv] --> RUN[CricketTestRun.write]
  RULES[StrikeRate and Innings<br/>the rules of the game] --> RUN
  RUN --> E[ExtentReports<br/>one entry per check]
  E -->|flush| HTML[00-cricket-test-run.html]
  T[CricketTestRunTest] -->|reads the entries| E
  T --> G{"Did the report catch<br/>the scorer's mistake?"}
```

## Step 0: test it by hand first

Take a calculator and the scorer's card. Strike rate is runs x 100 / balls, to one decimal place.
Write down what you expect before you look at any code:

| You check | You expect | The scorer wrote |
| --- | --- | --- |
| Arjun Mehta, 52 off 61 | 52 x 100 / 61 = 85.2 | 85.2 |
| Rohan Iyer, 64 off 58 | 64 x 100 / 58 = 110.3 | 110.3 |
| Kabir Nair, 31 off 37 | 31 x 100 / 37 = 83.8 | **84.0** (wrong) |
| Over 33: 4, 1, 0, 6, 2, 1 | 14 runs, `CHE 196/3` after `33.0` overs | |
| Who faces the first ball of over 34? | Kabir Nair (see step 2) | |

This table is a set of **test cases**: what to check and what should happen. The rest of this page
turns each row into code, and then into a report a manager could read.

## Step 1: test the rule before you report on it

A strike rate is a rule, not something only a report can show. So it gets a plain TestNG test that
runs in milliseconds.

[`StrikeRate.java`](../../src/test/java/io/github/logeshlodi/extentreports/reports/cricket/StrikeRate.java):

```java
return BigDecimal.valueOf(runs * 100L).divide(BigDecimal.valueOf(balls), 1, RoundingMode.HALF_UP);
```

[`StrikeRateTest.java`](../../src/test/java/io/github/logeshlodi/extentreports/reports/cricket/StrikeRateTest.java)
reads the correct card with a `@DataProvider`, so the test runs once for each batter:

```java
@Test(groups = {"local", "batting"}, dataProvider = "battingCard",
        description = "0a. Strike rate is runs x 100 / balls, to one decimal place")
public void matchesTheBattingCard(String batter, int runs, int balls, String strikeRate) {
    assertThat(StrikeRate.of(runs, balls)).as(batter).hasToString(strikeRate);
}
```

Two more tests check the edges a scorer knows: 0 runs off 0 balls is `0.0` (not a division by zero),
and negative runs are refused with an `IllegalArgumentException`.

Run it: `./mvnw test -Dtest=StrikeRateTest`

## Step 2: test the rules of an over

[`Innings.java`](../../src/test/java/io/github/logeshlodi/extentreports/reports/cricket/Innings.java)
keeps the score ball by ball. Two cricket rules decide who faces the next ball:

- an odd number of runs (1, 3, 5) means the batters crossed, so they swap ends;
- at the end of every over of six balls, the next over is bowled from the other end, so they swap again.

After a single off the last ball, both happen. So Kabir Nair, who hit that single, faces the first
ball of over 34 too. [`InningsTest.java`](../../src/test/java/io/github/logeshlodi/extentreports/reports/cricket/InningsTest.java)
checks it:

```java
innings.bowl(1);
assertThat(innings.striker()).as("first ball of over 34").isEqualTo("Kabir Nair");
```

Look at the `groups` in each `@Test`: `smoke`, `batting` or `bowling`. They say which part of the
game a test is about. Step 6 uses the same words in the report.

## Step 3: create a report and one entry

Now the report. [`CricketTestRun.java`](../../src/test/java/io/github/logeshlodi/extentreports/reports/cricket/CricketTestRun.java)
does what every Extent report does, in three lines:

```java
ExtentSparkReporter spark = new ExtentSparkReporter(reportFile.toFile()); // where the HTML goes
ExtentReports extent = new ExtentReports();                                 // the whole report
extent.attachReporter(spark);
```

Each check is one **entry** (an `ExtentTest`), made with `createTest(name, description)`. At the
very end, `extent.flush()` writes the HTML file. Forget `flush()` and there is no report at all.

## Step 4: log the steps

An entry is more useful when it says what was done, not only the result. The strike-rate entry logs
two INFO steps before its result:

```java
test.info("Read the row: " + line.runs() + " runs off " + line.balls() + " balls, scorer wrote " + line.strikeRate());
test.info("Work it out: " + line.runs() + " x 100 / " + line.balls() + " = " + worked);
```

The over entry goes further: each ball is a **child node** of the entry, so the report shows six
lines inside it, one per ball ("Ball 32.1: 4 to Rohan Iyer"). The first entry adds a small table
with `MarkupHelper.createTable(...)`: the batting card as the scorer wrote it.

## Step 5: pass, fail with a reason, skip

Every entry ends with a result:

- **PASS** when the value is right, for example the score after the over.
- **FAIL** with a reason a reader understands without the code: "Scorer wrote 84.0, but 31 x 100 / 37 = 83.8".
  A second table shows the expected and actual values side by side.
- **SKIP** when a check could not run at all. The ball-tracking review has no feed in this practice
  run, so it says so. A skip is not a failure.

So the report shows 8 passes, 1 failure and 1 skip.

## Step 6: categories, authors and devices

Every entry gets three kinds of tag, and the Spark report gives each kind its own filter page:

```java
extent.createTest("Over 33: Sanjay Pillai, six balls", "4, 1, 0, 6, 2, 1 is 14 runs")
        .assignCategory("bowling").assignAuthor(AUTHOR).assignDevice(STADIUM_SCREEN);
```

- **Category:** `smoke`, `batting` or `bowling`. Click `bowling` and you see only the bowling checks.
- **Author:** who wrote the check (`Logesh` or `qa-team`).
- **Device:** where the result would be shown (`stadium-screen` or `scoring-app`). In the browser
  tests, `TestListener` puts the browser's name here instead.

## Step 7: check the report, and keep the build green

Here is the puzzle. The report must show a red failure, but the build must stay green, or every
pull request would fail. [`CricketTestRunTest.java`](../../src/test/java/io/github/logeshlodi/extentreports/reports/cricket/CricketTestRunTest.java)
solves it the same way as `ExtentReportsFeaturesTest` does: the TestNG test checks that the report
**caught** the mistake.

```java
assertThat(extent.getStats().getParent())
        .containsEntry(Status.PASS, 8L)
        .containsEntry(Status.FAIL, 1L)
        .containsEntry(Status.SKIP, 1L);
```

If the scorer's mistake were not found, this test would fail. The run also writes a logged warning
through `LogUtils.warn`, so you see the mistake in the console and in `target/logs/test-automation.log`.

Other tests in the same class check that every entry is there, that the failure has its steps and its
reason, that the over has one node per ball, and that the tags fill the filters.

The other way this repository shows a failure on purpose is a separate TestNG group:
`AfterMethodReportingTest.failTest` is in the `learning-failures` group, so a normal run leaves it
out, and you run it with `./mvnw test -Dtest=AfterMethodReportingTest -Dgroups=learning-failures`.

## Break it on purpose

Each change below makes exactly one test fail. Make it, run
`./mvnw test -Dtest='io.github.logeshlodi.extentreports.reports.cricket.**'`, read the failure, then
put it back.

1. In `batting-card.csv`, change Rohan Iyer's strike rate from `110.3` to `110.0`. Only that row of
   `matchesTheBattingCard` fails, and the failure names the batter.
2. In `StrikeRate.of`, delete the `if (balls == 0)` block. `noBallsFacedIsZero` now fails with an
   `ArithmeticException`: 0 divided by 0 has no answer.
3. In `CricketTestRun.ballTrackingReview`, change `test.skip(` to `test.pass(`. The report now has
   9 passes and no skip, so `theScorersMistakeIsTheOnlyFailure` fails and prints the counts.

Maven's summary also shows one skipped test each time. That is the failed first try: the
`RetryAnalyzer` runs a failed test once more before it counts as failed ([Chapter 3](03-reporting-and-the-framework.md#idea-retrying-a-failed-test-step-13)).

## What you used, and where it is taught

| Step | Idea | Chapter |
| --- | --- | --- |
| 1 | A test without a browser, test data from a file, `@DataProvider` | [Chapter 2](02-selenium-and-page-objects.md) |
| 2 | TestNG groups, soft assertions, expected exceptions | [Chapter 1](01-setup.md), [Chapter 2](02-selenium-and-page-objects.md) |
| 3 | `ExtentReports`, `ExtentTest`, `flush()` | [Chapter 3](03-reporting-and-the-framework.md) |
| 4 | Steps, child nodes and markup | [Chapter 3](03-reporting-and-the-framework.md) |
| 5 | PASS, FAIL and SKIP | [Chapter 3](03-reporting-and-the-framework.md) |
| 6 | Categories, authors and devices | [Chapter 3](03-reporting-and-the-framework.md) |
| 7 | Checking a report, keeping the build green | [Chapter 3](03-reporting-and-the-framework.md), [Chapter 4](04-scale-and-delivery.md) |
