# Chapter 4: scale and delivery (roadmap steps 17 to 21)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Intermediate
- **You need first:** [Chapter 3](03-reporting-and-the-framework.md)
- **By the end you can:** run tests in parallel and on a Grid, read what CI does with every change,
  and find flaky tests from the results of many runs

## The big picture

```mermaid
flowchart LR
  PR[A change is pushed] --> CI[GitHub Actions]
  CI --> M[Matrix: OS, Java, browser]
  CI --> PA[Parallel: 3 at a time]
  CI --> GR[Selenium Grid in Docker]
  M & PA & GR --> REP[Extent reports<br/>as artifacts]
  REP --> H[Many runs kept]
  H --> RH[RunHistory<br/>trend, flaky, new failures]
```

## Idea: parallel execution (step 17)

### What it is

Running several tests at the same time, each in its own browser, instead of one after another.

### Why we need it

200 tests at 20 seconds each take over an hour one by one. Three at a time, about 20 minutes. Fast
feedback means people actually wait for the result before merging.

### Cricket comparison

Several net lanes at practice. Three batters train at once instead of queuing for one lane, and it
works only because each lane has its own bowler and its own stumps.

### In this repository

- `./mvnw test -Pparallel` runs test methods three at a time (the `parallel` profile in `pom.xml`).
- `./mvnw test-compile exec:exec -Dsuite=suites/parallel.xml` does the same from a TestNG suite file.
- It is safe because of the `ThreadLocal` in `DriverFactory` and `ExtentTestManager`
  ([Chapter 3](03-reporting-and-the-framework.md#idea-one-browser-per-thread-steps-14-and-15)).

### Common mistake

Tests that share data. Two tests that both change the same profile on the demo site will fight each
other in a parallel run. Each test should set up what it needs.

## Idea: Selenium Grid (step 18)

### What it is

A Grid is a set of machines that run browsers for your tests. A hub takes each request and sends it
to a free node (a machine with Chrome or Firefox).

### Why we need it

Your laptop has one or two browsers. A Grid can have many browsers and versions, on many machines,
so a big run spreads out.

### Cricket comparison

A tournament office sending teams to free grounds. The teams (tests) ask the office (hub), and the
office sends each one to a ground (node) that is free.

### In this repository

[`docker-compose.yml`](../../docker-compose.yml) starts a hub, a Chrome node and a Firefox node.

```bash
docker compose up -d
./mvnw test -Dgrid.url=http://localhost:4444 -Dbrowser=firefox
docker compose down
```

`DriverFactory` starts a `RemoteWebDriver` when `grid.url` is set, and a local browser when it is empty.

### Common mistake

Starting the tests before the Grid is ready. The CI job checks `http://localhost:4444/status` until
it says ready.

## Idea: CI with GitHub Actions (step 19)

### What it is

Continuous integration: a server builds and tests the code on every change. Here it is GitHub
Actions, described by the files in `.github/workflows`.

### Why we need it

"It works on my laptop" is not enough. CI runs the same tests on clean machines, on several
operating systems, Java versions and browsers, before anything is merged.

### Cricket comparison

The match referee's checks before play: the ball, the bats, the pitch. Every match, the same checks,
by someone who is not on either team.

### In this repository

[`ci.yml`](../../.github/workflows/ci.yml) has four jobs: a matrix (Ubuntu and Windows, Java 21 and
25, Chrome, Firefox and Edge), a parallel run, a Grid run, and a live-sites run that never blocks a
merge. Every job uploads its Extent report as an artifact and writes a test summary on the run's
page. [`docs.yml`](../../.github/workflows/docs.yml) checks the docs and
[`security.yml`](../../.github/workflows/security.yml) scans for security problems. The
[architecture](../architecture.md#3-what-ci-does-with-every-change) page draws all of it.

### Common mistake

Letting a public demo site block merges. Public sites go down for reasons that have nothing to do
with your code, so the live job has `continue-on-error: true`.

## Idea: run history and flaky tests (step 20)

### What it is

A report shows one run. A run history reads the results of many runs and finds patterns: is the
pass rate going up or down, which tests flip between pass and fail, which test failed for the first
time today.

### Why we need it

A flaky test fails one night in five. You never see it in one report. Across ten runs it stands out.

### Cricket comparison

A batter's form over the season, not one innings. One low score is bad luck; five in a row is a
problem. Only the history tells you which.

### In this repository

[`RunHistory`](../../src/test/java/io/github/logeshlodi/extentreports/reports/history/RunHistory.java)
reads the JUnit XML files in `src/test/resources/run-history/`, and `HistoryReport` writes one Extent
page. Run `./mvnw test -Dtest=RunHistoryTest` and open
`target/extent-reports/examples/19-run-history.html`. [report-tools.md](../report-tools.md) compares
this with Allure and other report tools.

### Common mistake

Calling a test flaky after one failure. A test that always passed and fails now is a **new failure**,
probably a real bug. Flaky means it flips back and forth.

## Idea: merging reports from many machines

### What it is

Each machine saves its results as a JSON file with `JsonFormatter`. A last step reads all the files
with `createDomainFromJsonArchive` and writes one Spark report.

### Why we need it

A big run is split over many machines ("shards"). Nobody wants to open ten reports; they want one.

### Cricket comparison

Matches played on different grounds on the same day, and one points table at the end of it.

### In this repository

`ExtentReportsFeaturesTest.jsonArchiveAndMerge` saves a run as JSON, then merges it into the next
report, `12-merged.html`.

### Common mistake

Merging HTML files. HTML is for people to read, not for programs. Keep the JSON and build the HTML
from it.

## Try it yourself

1. Run `./mvnw test -Pparallel -Dsite=local -Dheadless=true` and compare the time with a normal run.
2. Add a `run-4.xml` to `src/test/resources/run-history/` where `payByCard` passes, run
   `RunHistoryTest`, and check whether it is still called flaky.
3. Open the latest run of the CI workflow on GitHub, read its test summary, and download one report
   artifact.

## Quiz

1. What makes a parallel run safe here?
   <details><summary>Answer</summary>Each thread has its own browser and its own report entry, kept in a <code>ThreadLocal</code> in <code>DriverFactory</code> and <code>ExtentTestManager</code>.</details>
2. What does a Grid hub do?
   <details><summary>Answer</summary>It receives each request for a browser and sends it to a free node that has that browser.</details>
3. Why does the live-sites job not block a merge?
   <details><summary>Answer</summary>Public sites can be down or changed for reasons that have nothing to do with this code.</details>
4. What is the difference between a flaky test and a new failure?
   <details><summary>Answer</summary>A flaky test flips between pass and fail across runs. A new failure always passed before and fails now, which usually means a real bug.</details>

## Summary

- Parallel runs are fast and safe only with one browser per thread.
- A Grid spreads browsers over many machines.
- CI runs every test on clean machines for every change, and keeps the reports.
- Many runs together show trends and flaky tests that one report cannot.
- Merge JSON results, not HTML reports.

## Next

Read [enterprise-notes.md](../enterprise-notes.md), then work through
[interview-prep.md](../interview-prep.md). What to improve next is in the
[enhancement plan](../enhancement-plan.md).
