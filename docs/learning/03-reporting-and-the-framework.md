# Chapter 3: reporting and the framework (roadmap steps 11 to 16)

## About this chapter

- **Read time:** 35 minutes
- **Level:** Intermediate
- **You need first:** the [worked example](worked-example-cricket.md) and [Chapter 2](02-selenium-and-page-objects.md)
- **By the end you can:** write an Extent report by hand, explain how the listener writes one for
  every test, and explain why each thread needs its own browser and report entry

This is the heart of the repository. Most ideas here need no browser: run
`./mvnw test -Dtest=ExtentReportsFeaturesTest` and open each file in `target/extent-reports/examples/`
next to its test method.

## The big picture

```mermaid
flowchart TB
  TN[TestNG runs a test] -->|onTestStart| L[TestListener]
  L --> ETM[ExtentTestManager<br/>this thread's entry]
  ETM --> EM[ExtentManager<br/>the one report]
  TN -->|onTestFailure| L
  L -->|screenshot| DF[DriverFactory<br/>this thread's browser]
  TN -->|failed?| RA[RetryAnalyzer<br/>try once more]
  L -->|onFinish: flush| HTML[extent-report.html]
  C[Config] --> DF
  C --> RA
  L --> LOG[LogUtils<br/>the log file]
```

## Idea: the report, an entry and flush (step 11)

### What it is

`ExtentReports` is the whole report. Each `ExtentTest` is one entry in it, made with
`createTest(name, description)`. A reporter such as `ExtentSparkReporter` decides the file and its
look. `flush()` writes the file.

### Why we need it

These three pieces are in every Extent report, however big. Once you know them, every other feature
is one more method call.

### Cricket comparison

The scorebook (the report), one page per innings (an entry), and the moment the scorer copies the
final numbers onto the big board (`flush()`). Until then, the crowd sees nothing.

### In this repository

`ExtentReportsFeaturesTest.basics` writes `01-basics.html`. The cricket example does the same in
`CricketTestRun.write`, and `ExtentManager` does it once for the whole browser run.

### Common mistake

Forgetting `flush()`, or calling it only when every test passed. Then a failed run has no report,
which is exactly when you need one. `TestListener.onFinish` calls it after every `<test>`.

## Idea: statuses and steps

### What it is

Each line logged into an entry has a status: INFO, PASS, WARNING, SKIP or FAIL. The entry takes the
most severe status logged. A **node** is a child entry inside an entry, for steps or data rows.

### Why we need it

"Failed" alone says little. The steps before the failure show how far the test got, and the nodes
show which step went wrong.

### Cricket comparison

One bad ball can cost a match, however good the other five were. An over of five dots and a no-ball
is still an over with a no-ball. The worst status wins the same way.

### In this repository

- `ExtentReportsFeaturesTest.statuses` logs every status and checks that FAIL wins.
- `ExtentReportsFeaturesTest.nodes`, and the cricket over entry, with one node per ball.
- The cricket strike-rate entry logs two INFO steps, then PASS or FAIL.

### Common mistake

Logging a failure with `info(...)`. The entry stays green, and the report says all is well. Use
`fail(...)` for anything that is wrong.

## Idea: categories, authors and devices

### What it is

Tags on an entry: `assignCategory`, `assignAuthor` and `assignDevice`. The Spark report gives each
kind its own page with a filter.

### Why we need it

With 300 entries, nobody reads them all. A manager wants "all the login tests", a developer wants
"everything on Firefox", a lead wants "what did my team write".

### Cricket comparison

Filtering a season's stats: only the spinners, only the matches in Chennai, only one captain's games.
The same numbers, seen by the question you ask.

### In this repository

`ExtentReportsFeaturesTest.tags` shows all three. In the browser run, `TestListener` adds them for
you: the class name and every TestNG group as categories, and the browser as the device. The cricket
example uses `smoke`, `batting` and `bowling`.

### Common mistake

Spaces in tag names. Extent removes them, so "QA team" becomes "QAteam". Use one word or hyphens, as
the cricket example does with `qa-team`.

## Idea: screenshots and markup

### What it is

An entry can hold more than text: a screenshot (`MediaEntityBuilder`), a table, a code block, a
coloured label or a list (`MarkupHelper`), and an exception with its stack trace.

### Why we need it

A screenshot of the page at the moment of failure often explains the bug in one look. A table of
expected and actual values is quicker to read than a sentence.

### Cricket comparison

The replay on the big screen. The umpire's decision is the status; the replay is the evidence that
lets everyone agree with it.

### In this repository

- `ExtentReportsFeaturesTest.media` embeds a screenshot as Base64 text inside the HTML, so the report
  is one file you can send anywhere.
- `ExtentReportsFeaturesTest.markup` shows each kind of markup, and `exceptions` a stack trace.
- `TestListener` adds a screenshot to every failed browser test; `ControlsPage` adds one to each step
  of the controls tests.
- The cricket failure adds a table: field, expected, actual.

### Common mistake

Saving screenshots as separate files and sending only the HTML. The pictures are then missing.
Base64 keeps them inside the report.

## Idea: reporting from a listener (step 12)

### What it is

A TestNG listener is a class that TestNG calls when something happens: a test starts, passes, fails
or is skipped. `TestListener` writes the report entry each time.

### Why we need it

Without it, every test would start its own entry and log its own result. That is the same ten lines
in every test, and one forgotten line means a missing entry.

### Cricket comparison

The official scorer. Batters do not write their own runs down. The scorer watches every ball and
records it the same way, whoever is batting.

### In this repository

[`TestListener`](../../src/test/java/io/github/logeshlodi/extentreports/listeners/TestListener.java)
is attached with `@Listeners(TestListener.class)` on
[`BaseTest`](../../src/test/java/io/github/logeshlodi/extentreports/tests/BaseTest.java).
[`AfterMethodReportingTest`](../../src/test/java/io/github/logeshlodi/extentreports/reports/examples/AfterMethodReportingTest.java)
shows the older way, with `@BeforeMethod` and `@AfterMethod` and no listener, so you can see what
the listener saves you from.

### Common mistake

A listener that runs three times. Maven runs TestNG through the JUnit Platform, which first does
"dry runs" to find the tests. `TestListener` returns early when `testng.mode.dryrun` is `true`.

## Idea: retrying a failed test (step 13)

### What it is

A retry analyzer tells TestNG to run a failed test again. `RetryAnalyzer` allows `retry.max` more
tries (1 by default).

### Why we need it

A public site can be slow for a moment. One retry stops that from failing the whole run. But a retry
also hides a flaky test, so every retried test is tagged `retried` in the report.

### Cricket comparison

A review. The batter can ask for one, but a team has only a few. Use them for real doubt, and notice
the batter who reviews every decision.

### In this repository

[`RetryAnalyzer`](../../src/test/java/io/github/logeshlodi/extentreports/listeners/RetryAnalyzer.java)
counts the tries. [`AnnotationTransformer`](../../src/test/java/io/github/logeshlodi/extentreports/listeners/AnnotationTransformer.java)
gives it to every `@Test`, so no test has to name it. `ExtentReportsFeaturesTest.keepLastRetryOnly` shows
`keepLastRetryOnly`, which keeps only a retried test's last result.

### Common mistake

Setting `retry.max` to 3 and never looking at what was retried. The build goes green and the flaky
test stays flaky. Keep it low, and read the `retried` category.

## Idea: one browser per thread (steps 14 and 15)

### What it is

`DriverFactory` keeps each test's browser in a `ThreadLocal`: a box where each thread sees only its
own value. `ExtentTestManager` does the same for the report entry. `Config` reads settings such as
`browser` from `-D`, then environment variables, then `config.properties`.

### Why we need it

When tests run at the same time, a shared `static WebDriver` means two tests drive one browser and
both fail. With a `ThreadLocal`, each test has its own browser and its own entry.

### Cricket comparison

Net practice with several lanes. Each batter has their own lane and bowler. Nobody's ball ends up in
someone else's net.

### In this repository

- [`DriverFactory`](../../src/test/java/io/github/logeshlodi/extentreports/driver/DriverFactory.java):
  `start()`, `getDriver()`, `quit()`, with the options for each browser, headless and Grid.
- [`ExtentTestManager`](../../src/test/java/io/github/logeshlodi/extentreports/reports/ExtentTestManager.java):
  `startTest()`, `getTest()`, `endTest()`.
- [`ExtentManager`](../../src/test/java/io/github/logeshlodi/extentreports/reports/ExtentManager.java):
  the one shared `ExtentReports`, made once and safely, by a holder class.
- [`Config`](../../src/test/java/io/github/logeshlodi/extentreports/config/Config.java): try
  `./mvnw test -Dbrowser=firefox`, or `HEADLESS=true ./mvnw test`.

### Common mistake

Forgetting `remove()` on a `ThreadLocal`. Thread pools reuse threads, so the next test can find the
last test's browser. `DriverFactory.quit()` and `ExtentTestManager.endTest()` both remove the value.

## Idea: logging (step 16)

### What it is

A log is a running diary of the test run, written to the console and to
`target/logs/test-automation.log`. `LogUtils` wraps Log4j 2 with `info`, `warn` and `error`.

### Why we need it

The report shows results. The log shows everything in between: which browser started, which test
was retried, what the listener did. It is where you look when the report is not enough.

### Cricket comparison

The ball-by-ball commentary text. The scorecard gives the totals; the commentary tells you how the
wicket fell.

### In this repository

[`LogUtils`](../../src/test/java/io/github/logeshlodi/extentreports/logs/LogUtils.java) and
`src/test/resources/log4j2.properties`. The cricket run logs a warning for the scorer's mistake.
`JsErrorLogUtils` reads the browser's own console errors.

### Common mistake

Logging with `System.out.println`. It has no time, no level and no file. Use the logger.

## Try it yourself

1. In `ExtentReportsFeaturesTest.tags`, add a second author, run the class and find it on the
   Author page of `04-tags.html`.
2. In `CricketTestRun`, give the ball-tracking review the `smoke` category as well. Run the cricket
   tests and open the report's Tags page.
3. Run `./mvnw test -Dtest=AfterMethodReportingTest -Dgroups=learning-failures` and open
   `target/extent-reports/examples/after-method.html` to see a red entry with its stack trace.

## Quiz

1. When is the HTML file written?
   <details><summary>Answer</summary>On <code>flush()</code>. Before that, everything is only in memory.</details>
2. An entry logs PASS, WARNING and FAIL. What is its status?
   <details><summary>Answer</summary>FAIL. An entry takes the most severe status logged.</details>
3. Why does the listener, and not each test, create the report entries?
   <details><summary>Answer</summary>So every test gets an entry with no extra code, the same way each time, and nobody can forget one.</details>
4. Why a `ThreadLocal` for the driver?
   <details><summary>Answer</summary>In a parallel run each thread needs its own browser. A <code>ThreadLocal</code> gives each thread its own value without locks.</details>
5. Why tag retried tests?
   <details><summary>Answer</summary>A retry can hide a flaky test. The <code>retried</code> tag keeps it visible in the report so someone fixes it.</details>

## Summary

- `ExtentReports` is the report, `ExtentTest` an entry, `flush()` writes the file.
- The worst status logged wins; nodes hold the steps.
- Tags give every kind of reader their own filter.
- `TestListener` writes an entry for every test; `RetryAnalyzer` retries and the report shows it.
- One browser and one entry per thread, kept in a `ThreadLocal`.

## Next

[Chapter 4: scale and delivery](04-scale-and-delivery.md). Interview questions on Extent are in
[interview-prep.md](../interview-prep.md#4-extentreports).
