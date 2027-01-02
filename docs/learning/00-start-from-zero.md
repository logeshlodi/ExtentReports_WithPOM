# Chapter 0: start from zero

## About this chapter

- **Read time:** 20 minutes
- **Level:** Beginner, no testing or programming needed
- **You need first:** nothing. A computer with Java 21 and this repository on it helps, see the [README](../../README.md#prerequisites).
- **By the end you can:** explain what testing, Selenium, TestNG and a test report are, and make your first report

## The big picture

```mermaid
flowchart LR
  T[Your test code in Java] -->|run by| N[TestNG]
  T -->|commands| S[Selenium WebDriver]
  S --> B[Chrome, Firefox or Edge]
  B -->|what the page shows| T
  N -->|pass, fail or skip| L[TestListener]
  L --> E[ExtentReports]
  E --> H[An HTML report<br/>anyone can open]
```

Your test tells Selenium what to do in the browser, and checks what comes back. TestNG runs the
tests and knows which passed. ExtentReports turns all of that into one web page that a whole team
can read.

## Idea: software testing

### What it is

Testing means checking that software does what it should. You try it, you compare what happens
with what should happen, and you report any difference.

### Why we need it

Software is written by people, and people make mistakes. A bug found by a tester costs a little.
The same bug found by a customer costs money, time and trust.

### Cricket comparison

Think of the third umpire. The on-field umpire gives a decision, and the third umpire checks it
against the replay before it counts. A tester is the third umpire for software: nothing goes out
until someone has checked it against what should happen.

The comparison stops here: an umpire checks one decision, while a tester checks the same things
again and again, every time the software changes.

### In this repository

Every Java class ending in `Test` under `src/test/java` is one set of checks. Open
[`StrikeRateTest.java`](../../src/test/java/io/github/logeshlodi/extentreports/reports/cricket/StrikeRateTest.java):
it checks that a batter's strike rate is worked out correctly.

### Common mistake

Believing that "no bugs found" means "no bugs". Testing shows that bugs are there. It can never
prove that none are left. Good testers choose their checks so that the important bugs are found first.

## Idea: manual and automated testing

### What it is

In manual testing a person clicks through the app. In automated testing a program does the clicks
and the checks, and a person reads the result.

### Why we need it

A person gets tired and bored doing the same 200 checks before every release. A program runs them
in minutes, the same way every time, even at 3 AM.

### Cricket comparison

Ball-tracking follows every ball the same way, every time, all day. A commentator's eye is better
at noticing something new and odd. Teams use both, and so do testers: automation for the repeated
checks, people for exploring.

### In this repository

This whole repository is automated tests. `./mvnw test -Dsite=local` runs all of them on local copies
of the practice sites. The [worked example](worked-example-cricket.md) shows the same checks done
by hand first, with a calculator, then by a test.

### Common mistake

Automating everything. Automate the checks that repeat and matter. Explore the rest by hand.

## Idea: a test report

### What it is

A test report is a page that lists every test with its result: passed, failed or skipped. A good
report also shows the steps each test took and, for a failure, why it failed.

### Why we need it

The people who decide "can we release?" do not read Java. They read the report. A failure that only
says "AssertionError" helps nobody; a failure that says "Scorer wrote 84.0, but 31 x 100 / 37 = 83.8"
tells anyone what went wrong.

### Cricket comparison

A scorecard. Each ball is recorded the same way (bowler, batter, runs), so anyone can read the
match afterwards, even someone who did not watch it. A test report is the scorecard of a test run.

### In this repository

ExtentReports is the reporting library here. Run the cricket example and open its report:

```bash
./mvnw test -Dtest='io.github.logeshlodi.extentreports.reports.cricket.**'
```

Then open `target/extent-reports/examples/00-cricket-test-run.html` in your browser.

### Common mistake

Writing failures for yourself only. "Expected true but was false" means nothing a week later. Say
what was checked and what was wrong, in words.

## Idea: Selenium WebDriver

### What it is

Selenium WebDriver is a free tool that lets a program control a web browser: open a page, click,
type and read what the page shows.

### Why we need it

Without it, a program cannot use a website the way a person does. With it, your Java code can be
the person at the keyboard.

### Cricket comparison

A captain does not bowl every ball. The captain tells the bowler what to bowl and where the
fielders stand. Your test is the captain, Selenium passes the instructions on, and the browser is
the bowler who actually does it.

### In this repository

[`driver/DriverFactory.java`](../../src/test/java/io/github/logeshlodi/extentreports/driver/DriverFactory.java)
starts the browser. Selenium Manager, which comes inside Selenium, finds or downloads the right
browser driver for you.

### Common mistake

Forgetting to close the browser. Every test must end with `driver.quit()`, or old browsers pile up
and slow the computer down. Here `BaseTest.quitBrowser()` does it after every test, even when a
test fails.

## Idea: Java, Maven and TestNG

### What it is

- **Java** is the programming language the tests are written in.
- **Maven** builds the project: it downloads the libraries and runs the tests. `./mvnw` is a small
  script that downloads the right Maven for you.
- **TestNG** is the test framework: it finds methods marked `@Test`, runs them, and tells listeners
  such as `TestListener` what happened to each one.

### Why we need it

Selenium only controls the browser, and Extent only draws the report. You still need a language to
write steps in, a tool to build and run them, and a framework to say which code is a test and
whether it passed.

### Cricket comparison

Selenium is the bat and Extent is the scoreboard. Java is the player's skill, Maven is the kit bag
that brings everything to the ground, and TestNG is the umpire who decides whether each ball was
out or not out.

### In this repository

[`pom.xml`](../../pom.xml) lists every library and its version in `<properties>`. The
[README](../../README.md#technology-stack) says why each one is there.

### Common mistake

Installing Maven by hand and getting a different version. Use `./mvnw` (`mvnw.cmd` on Windows):
everyone then builds with the same Maven.

## Try it yourself

1. Run the cricket example with the command above and count the tests in Maven's summary.
2. Open `00-cricket-test-run.html`. Find the one red entry and read its reason.
3. Open [`scorer-card.csv`](../../src/test/resources/cricket/scorer-card.csv) and work out Kabir
   Nair's strike rate yourself. Do you agree with the report?

## Quiz

1. What are the three results a test can have in this report?
   <details><summary>Answer</summary>PASS, FAIL and SKIP. A skip means the test could not run at all, which is not the same as failing.</details>
2. Who drives the browser: TestNG or Selenium?
   <details><summary>Answer</summary>Selenium. TestNG runs the test methods and records their results; Selenium does the clicking and reading in the browser.</details>
3. Why use `./mvnw` and not your own Maven?
   <details><summary>Answer</summary>The wrapper downloads the Maven version the project was built with, so everyone gets the same build.</details>
4. Does "all tests passed" mean the software has no bugs?
   <details><summary>Answer</summary>No. It means the things the tests check work. Bugs can hide where no test looks.</details>

## Summary

- Testing compares what happens with what should happen.
- Automation repeats checks quickly and the same way every time.
- Selenium controls a browser; TestNG runs the tests; Extent writes the report.
- A good report says what was checked and why a check failed.
- `./mvnw` builds and runs everything.

## Next

[Worked example: a cricket test run and its report](worked-example-cricket.md), then
[Chapter 1: setup](01-setup.md).
