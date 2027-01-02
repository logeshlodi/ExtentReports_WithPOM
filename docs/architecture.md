# Architecture

How the parts of this repository fit together, what happens when one test runs, and what CI does
with every change. The same three diagrams are in each of these learning repositories, so you can
compare them. Words you do not know are in the [glossary](learning/glossary.md).

## 1. The parts

Everything is test code under `src/test`. Arrows show who uses whom.

```mermaid
flowchart TB
  subgraph Tests[Tests]
    CR[reports/cricket<br/>the worked example, no browser]
    EX[reports/examples<br/>13 Extent features, no browser]
    HI[reports/history<br/>run history from JUnit XML]
    BT[tests, pagefactory<br/>browser tests]
  end
  subgraph Framework[Framework: shared by every browser test]
    BASE[BaseTest<br/>a browser before, quit after]
    TL[TestListener<br/>one entry per test, screenshot on failure]
    RA[RetryAnalyzer and AnnotationTransformer]
    DF[DriverFactory<br/>ThreadLocal WebDriver]
    ETM[ExtentTestManager<br/>ThreadLocal ExtentTest]
    EM[ExtentManager<br/>the one ExtentReports]
    CFG[Config<br/>-D, environment, config.properties]
    PSS[PracticeSiteServer<br/>live URL or local copy]
  end
  subgraph Pages[Page objects]
    PO[pages, pages/controls]
    CO[components]
  end
  BT --> BASE --> DF --> CFG
  BASE -.->|"@Listeners"| TL --> ETM --> EM
  TL --> DF
  RA --> CFG
  BT --> PO --> PSS
  PO --> CO
  EM --> HTML[(target/extent-reports/<br/>extent-report.html)]
  CR & EX & HI --> OWN[(their own reports in<br/>target/extent-reports/examples)]
  DF --> B[Browser, local or on a Grid]
```

Three decisions hold it together:

- **Tests never write the report themselves.** `TestListener` turns each TestNG event into a report
  entry, so a new browser test gets reporting with no extra code.
- **One browser and one entry per thread.** `DriverFactory` and `ExtentTestManager` keep them in a
  `ThreadLocal`, which makes parallel runs safe.
- **Live by default, local when asked.** `PracticeSiteServer.page(...)` opens the public practice
  site, or with `-Dsite=local` a local copy served on `127.0.0.1`, so CI's main jobs do not depend
  on someone else's website.

The report examples (`reports/cricket`, `reports/examples`, `reports/history`) build their own small
reports by hand, so you can see every line of Extent code in one file.

## 2. What happens when one test runs

The worked example's run, from start to finish: `CricketTestRunTest` asks `CricketTestRun` to check
the scorer's card and the next over, then checks the report it wrote.

```mermaid
sequenceDiagram
  autonumber
  participant N as TestNG
  participant T as CricketTestRunTest
  participant C as ScorerCard
  participant R as CricketTestRun
  participant E as ExtentReports
  participant F as 00-cricket-test-run.html
  N->>T: @BeforeClass runTheChecks()
  T->>C: read("scorer-card.csv")
  C-->>T: five lines, one per batter
  T->>R: write(report file, lines)
  R->>E: createTest("Over 33: Sanjay Pillai, six balls")
  R->>E: createNode per ball, then pass("CHE 196/3")
  R->>E: createTest("Strike rate: Kabir Nair")
  R->>E: info(steps), fail("Scorer wrote 84.0, but 31 x 100 / 37 = 83.8")
  R->>E: createTest("Review: ball-tracking"), skip(reason)
  R->>E: flush()
  E->>F: write the HTML
  R-->>T: the report
  N->>T: @Test theScorersMistakeIsTheOnlyFailure()
  T->>E: getStats()
  E-->>T: 8 passed, 1 failed, 1 skipped
  T->>T: assertThat(...) passes: the report caught the mistake
  N->>N: write target/surefire-reports
```

In a browser test the same job is split up: `BaseTest` starts the browser, `TestListener` creates
the entry in `onTestStart`, the test talks only to page objects, and `TestListener` adds the result
(and a screenshot on failure) before `BaseTest` quits the browser.

## 3. What CI does with every change

[`.github/workflows`](../.github/workflows) runs on every pull request and every push to `main`.

```mermaid
flowchart LR
  PR[Pull request or push] --> CI
  PR --> DOCS[Docs check<br/>links, Markdown, diagrams, actionlint]
  PR --> SEC[Security<br/>CodeQL, secrets in new commits,<br/>new dependencies]
  subgraph CI[CI workflow]
    M[test matrix<br/>Ubuntu and Windows, Java 21 and 25,<br/>Chrome, Firefox, Edge] --> SUM[Test summary on the run page]
    PA[parallel<br/>three at a time] --> SUM
    GR[grid<br/>Selenium Grid in Docker] --> SUM
    LV[live demo sites<br/>not blocking] --> SUM
  end
  CI --> ART[Extent reports, logs and results<br/>as downloadable artifacts]
  W[Weekly, Monday] --> CI
  DB[Dependabot, weekly] --> PR
```

- **Blocking checks** must be green before a pull request is merged: the test matrix, parallel and
  Grid jobs, the docs check and security.
- **Not blocking:** the live-sites job, because a public demo site can be down or changed for
  reasons that have nothing to do with this code.
- Every run shows a short test summary (passed, failed, skipped) on its page, and keeps the Extent
  reports as artifacts for a few weeks.

## See also

- [Learning order](learning/README.md) and [start here](learning/start-here.md)
- [Enhancement plan](enhancement-plan.md): what to improve next
- [Enterprise notes](enterprise-notes.md): how a company would run this at scale
