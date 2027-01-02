# Changelog

## Unreleased

### Beginner kit (January 2027)

- The same layout as in the other learning repositories:
  - `docs/learning/`: [start here](docs/learning/start-here.md), a [learning order](docs/learning/README.md)
    with Read, Run, Try and Check for each step, chapters 0 to 4 in plain English with a cricket comparison for
    every idea (one per stage of the roadmap), a [chapter template](docs/learning/chapter-template.md) and a
    [glossary](docs/learning/glossary.md);
  - a worked example, a cricket test run and its Extent report: `reports/cricket` (`StrikeRate`, `Innings`,
    `ScorerCard`, `CricketTestRun` and 13 test methods, 17 runs, no browser) with the test data
    `src/test/resources/cricket/batting-card.csv` and `scorer-card.csv`. The report shows passes, one failure
    with its reason and steps (a wrong strike rate on the scorer's card), a skip, categories, authors and
    devices; the TestNG tests check that the report caught the mistake, so the build stays green. In
    `suites/all.xml`. Teams and players are made up;
  - [cheat sheet](docs/cheat-sheet.md), [architecture](docs/architecture.md) with three Mermaid diagrams, and an
    [enhancement plan](docs/enhancement-plan.md); links from the README, the roadmap (new stage 0) and a new
    section 0 in the interview prep.
- CI: new `docs.yml` (links and anchors, Markdown rules, Mermaid diagrams, actionlint) and `security.yml` (CodeQL
  for Java and the workflows, gitleaks on each change's commits, dependency review), and a test summary on the
  run's page in every test job (`.github/scripts/test-summary.py`, which also replaces the live job's own totals step).

### Interview notes (December 29, 2026)

- `docs/interview-prep.md`: new first section, "How to explain this repo in an interview" (two-minute answer,
  design choices, one problem solved, follow-up questions, what I would improve); the README's Documentation
  list links it.
- Removed six leftover `javac.20261227_*.args` files from the repository root and ignored `javac.*.args`.

### Every common control (December 2026)

- `pages/controls`: one page object per practice page; their parent `ControlsPage` writes each step into
  the Extent entry and each result with a screenshot. `tests/controls` (5 classes, 33 tests, groups
  `local` and `live`) covers form controls, drop-downs, dialogs, frames, windows, shadow DOM, mouse,
  keyboard, scrolling, files, date picker, tables, dynamic elements, basic auth, cookies, storage,
  screenshots, links, images and geolocation. `suites/controls.xml`, also in `suites/all.xml`.

### Run history (December 2026)

- Lesson 19, `reports/history/RunHistory` and `HistoryReport`: read JUnit XML results from several runs
  (three made-up runs in `src/test/resources/run-history/`, parsed with external entities switched off),
  work out the pass-rate trend, flaky tests, new failures and slowest tests, and write one Extent page.
  `RunHistoryTest` (6 tests, no browser) is in the `local` group and `suites/all.xml`.
- `docs/report-tools.md`: ExtentReports, Allure, Ortoni Report, Multiple Cucumber HTML Reporter and
  Reporter Engine compared. The history idea comes from those bookmarked projects; the code is new.

### Restored from the old version (December 2026)

- `reports/examples/AfterMethodReportingTest`: the classic way to write an Extent report with
  no listener (report and system info in `@BeforeClass`, PASS/FAIL/SKIP from `ITestResult` in
  `@AfterMethod`, `flush()` in `@AfterClass`, a `SkipException` test). It comes from the 2022
  `feature-9` branch, which did this with the ExtentReports 2 API; it is rewritten for
  ExtentReports 5 and runs in `./mvnw verify` and in `suites/all.xml`. Its deliberately failing
  test is in the `learning-failures` group, so the normal run leaves it out.

### Changed: shared naming convention (December 2026)

Folders, classes, methods and variables now follow the naming convention shared by all the
learning repos. No test, URL, locator, assertion or checked message changed, and CI runs the same
tests as before.

- Maven artifactId `extentreports-withpom` is now `learn-extent-reports` (groupId `io.github.logeshlodi`).
- Every package moved under `io.github.logeshlodi.extentreports`. `pageObjects` and `pages` merged
  into `pages`; `testCases` and `tests` merged into `tests`; `pageFactoryWithoutAnnotations` is now
  `pagefactory`, `pageComponents` is now `components` and `extentreports` is now `reports`.
- Classes renamed to end in their role:
  `LoginWithoutFindBy` -> `LoginWithoutFindByTest`, `LoginPageObjects` -> `OrangeHrmLoginPage`,
  `UpdateProfileObjects` -> `UpdateProfilePage`, `AdvancedFindByObjects` -> `AdvancedFindByPage`,
  `LoginPage` -> `SauceDemoLoginPage`, `LoginTestCase` -> `OrangeHrmLoginTest`,
  `UpdateProfile` -> `UpdateProfileTest`, `LoginTest` -> `SauceDemoLoginTest`,
  `MainMenu` -> `MainMenuComponent`, `Retry` -> `RetryAnalyzer`, `Log` -> `LogUtils`,
  `JSErrorLogs` -> `JsErrorLogUtils`, `PracticeSite` -> `PracticeSiteServer`.
- Methods: `goToURL` -> `open`, `loginToURL` -> `login`, `goToLoginPage_HomePage` -> `logout`,
  `verifyLogError` -> `verifyConsoleError`, `methodLevelSetup`/`teardown` -> `startBrowser`/`quitBrowser`;
  test methods lost their underscores (for example `invalidLoginTest_EmptyUser` ->
  `invalidLoginWithEmptyUsername`, `invalidLoginTest_DataDriven` -> `invalidLoginDataDriven`).
- Unclear variables got descriptive names (`o` -> `browserOptions`, `in` -> `pageStream`,
  `userNameId` -> `usernameInput`, `OUT` -> `REPORT_DIR` and others).
- Suite files moved to `suites/` with kebab-case names: `testng_All.xml` -> `suites/all.xml`,
  `testng_Main.xml` -> `suites/page-factory.xml`, `testng_Parallel.xml` -> `suites/parallel.xml`,
  `testng_Test.xml` -> `suites/fluent-login.xml`. Use `-Dsuite=suites/all.xml` with `exec:exec`.
- `docs/enterprise-perspective.md` is now `docs/enterprise-notes.md`.
- Migration: update imports to the new packages, and pass the listener as
  `io.github.logeshlodi.extentreports.listeners.AnnotationTransformer`.

## Every example on a live site (December 2026)

- Before: CI ran every browser example only against local copies of phptravels and the nopCommerce
  admin demo (both block automated browsers); only one test (`loginLiveOrangeHrm`) ran live.
- Now every browser example opens a live public practice site by default, and the same test runs on
  a local copy with `-Dsite=local` (`SITE=local` in the fast CI jobs). The live CI job runs all of
  them with `-Plive` and with `testng_All.xml`.
  - PageFactory examples (`LoginWithoutFindBy`, `LoginTestCase`, `UpdateProfile`,
    `AdvancedPageFactoryTest`): the OrangeHRM demo (login, side menu, My Info > Contact Details).
    `AccountMenu` became `MainMenu`; `loginLiveOrangeHrm` merged into `LoginWithoutFindBy.login`.
  - Fluent login tests (`LoginTest`): Sauce Demo, with its messages; `verifyLoginUserName` and
    `verifyLoginPassword` became `verifyErrorMessage`.
  - Console error check: the-internet's JavaScript error page (`pages/JavaScriptErrorPage`, new test
    `consoleErrorTest_PageScriptFails`).
  - Local copies rewritten to mirror those pages (`hrm/`, `saucedemo/`, `the-internet/`).

## Laptop files reviewed (December 2026)

- `docs/laptop-files.md` records the `laptop-files` branch commit: the laptop pom compared with the
  modernized pom, IDE files and run output left out of git, and WebDriverManager documented as a
  second way to get a driver (roadmap step 15).

## Project folder flattened (December 2026)

- The project files moved from the `ExtentReports_WithPOM/` subfolder to the repository root, so a clone opens
  straight into the project. CI, Dependabot, ignore rules and docs now use root paths.

## 2.0.0 (December 2026): modernization

Done in three pull requests: phase 1 foundation, phase 2 learning modules, phase 3 documentation.

### Added
- Maven wrapper (Maven 3.10.3), Java 21 release with CI on 21 and 25.
- `config.Config`, `driver.DriverFactory` (ThreadLocal, headless, Grid, Chrome/Firefox/Edge/Safari).
- `practice.PracticeSite` and practice pages that replace phptravels and the nopCommerce admin demo.
- ExtentReports feature examples (13), Page Component Model, advanced PageFactory annotations, soft assertions, data-driven and parallel tests.
- `testng_All.xml`, `testng_Parallel.xml`, `docker-compose.yml` (Selenium Grid 4).
- GitHub Actions (OS/Java/browser matrix, parallel, Grid, live), Dependabot, issue and PR templates, CODEOWNERS, SECURITY and CONTRIBUTING.
- README, learning roadmap, interview prep, enterprise notes, execution guide, validation report.
- MIT licence.

### Changed
- Selenium 4.19.1 to 4.55.0, TestNG 7.9.0 to 7.13.0 (on the JUnit Platform), ExtentReports 5.0.8 to 5.1.2, Surefire 3.0.0-M5 to 3.7.0, assertions to AssertJ 3.27.7, Log4j kept at 2.26.1 through its BOM.
- All examples moved from `src/main/java` to `src/test/java`. Package and class names kept.
- `TestListener` creates report entries itself; `Retry` reads `retry.max`.
- PageFactory fields are private instance fields; explicit waits replace `Thread.sleep`.

### Fixed
- `BaseTest`'s constructor opened and closed a Chrome window each time it was created.
- `ExtentManager` attached a new reporter on every call.
- `ExtentTestManager` used a non-thread-safe map keyed by the deprecated `Thread.getId()`.
- Surefire pointed at a `TestNG.xml` that did not exist.
- `log4j2.properties` sat in `src/test/resource` (missing "s"), so it was never loaded.
- A page object kept in a field was shared between parallel data-provider rows.

### Removed
- Committed build output: `test-output/`, `extent-reports/extent-report.html`, `chromedriver.log`.
- Eclipse `.classpath`, `.project`, `.settings` (the classpath pointed at jars on a D: drive).
- `extent.properties` (for the ExtentReports TestNG adapter, which this project doesn't use).

### Migration notes
- The report is now `target/extent-reports/extent-report.html`.
- Tests no longer take a `Method` parameter or call `startTest`; extend `tests.BaseTest`.
- Create PageFactory objects with `new LoginPageObjects(driver)` instead of `PageFactory.initElements(driver, X.class)` plus static fields.
- Use `loginPage()` in tests instead of the old `loginPage` field.
- Run suite files with `./mvnw test-compile exec:exec -Dsuite=...`; `./mvnw test` selects by group.

## 1.x (2021 to 2024)
- Original learning version: PageFactory and fluent page objects, ExtentReports 5 with a TestNG listener and retry, Log4j 2.
