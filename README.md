# ExtentReports with the Page Object Model

[![CI](https://github.com/logeshlodi/ExtentReports_WithPOM/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/ExtentReports_WithPOM/actions/workflows/ci.yml)
![Java 21 | 25](https://img.shields.io/badge/Java-21%20%7C%2025-blue)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-43B02A)
![TestNG 7.13](https://img.shields.io/badge/TestNG-7.13-orange)
![ExtentReports 5.1](https://img.shields.io/badge/ExtentReports-5.1-purple)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A learning project for UI test automation with **Selenium WebDriver**, **TestNG** and **ExtentReports 5**, built around the **Page Object Model**. It started in 2021 as a practice repo and was modernized in December 2026. It still follows the same learning path, from a bare PageFactory page to a small framework with listeners, retries, reports, parallel runs and a Selenium Grid.

Every example runs **offline**. The tests start a tiny web server with practice pages, so no demo website has to be up.

## What you will learn

| # | Topic | Where |
|---|-------|-------|
| 1 | PageFactory with no annotations (fields found by id or name) | `pageFactoryWithoutAnnotations/LoginWithoutFindBy` |
| 2 | PageFactory with `@FindBy` and `How` | `pageObjects/LoginPageObjects`, `testCases/LoginTestCase` |
| 3 | Two page objects in one flow, explicit waits | `pageObjects/UpdateProfileObjects`, `testCases/UpdateProfile` |
| 4 | `@FindBys`, `@FindAll`, `@CacheLookup`, `AjaxElementLocatorFactory` | `pageObjects/AdvancedFindByObjects` |
| 5 | Page Component Model | `pageComponents/AccountMenu` |
| 6 | Fluent page objects with a base page | `pages/BasePage`, `pages/LoginPage`, `tests/LoginTest` |
| 7 | Hard and soft assertions (AssertJ) | `tests/LoginTest`, `testCases/AdvancedPageFactoryTest` |
| 8 | Data-driven tests with `@DataProvider` | `tests/LoginTest.invalidLoginTest_DataDriven` |
| 9 | ExtentReports 5, feature by feature (no browser) | `extentreports/examples/ExtentReportsFeaturesTest` |
| 10 | Reporting from a TestNG listener, screenshots on failure | `listeners/TestListener`, `extentreports/*` |
| 11 | Retrying failed tests | `listeners/Retry`, `listeners/AnnotationTransformer` |
| 12 | Configuration from properties, `-D` flags and env vars | `config/Config`, `config.properties` |
| 13 | Thread-safe drivers, headless, cross-browser | `driver/DriverFactory` |
| 14 | Browser console logs | `logs/JSErrorLogs` |
| 15 | Logging with Log4j 2 | `logs/Log`, `log4j2.properties` |
| 16 | Parallel execution | `-Pparallel`, `testng_Parallel.xml` |
| 17 | Selenium Grid in Docker | `docker-compose.yml` |
| 18 | CI with GitHub Actions | `.github/workflows/ci.yml` |

The full path, with what to read and try at each step, is in [docs/learning-roadmap.md](docs/learning-roadmap.md). Interview questions for every topic are in [docs/interview-prep.md](docs/interview-prep.md).

## Technology stack

| Tool | Version | Why |
|------|---------|-----|
| Java | 21+ (CI on 21 and 25) | Current LTS releases; `switch` expressions and pattern matching are used where they read better |
| Maven (wrapper) | 3.10.3 | `./mvnw` downloads the right Maven, so nothing needs installing |
| Selenium | 4.55.0 | Selenium Manager finds browser drivers by itself |
| TestNG | 7.13.0 | Groups, listeners, data providers, retry, parallel |
| ExtentReports | 5.1.2 | HTML (Spark) and JSON reports |
| AssertJ | 3.27.7 | Readable assertions and soft assertions (TestNG 7.13 deprecates its own `Assert`) |
| Log4j 2 | 2.26.1 | Logging, with the SLF4J bridge for Selenium's logs |
| Surefire | 3.7.0 | Runs TestNG through the JUnit Platform (`testng-engine`) |

## Folder structure

```
ExtentReports_WithPOM/            repository root, the Maven project
├── pom.xml                       versions, plugins, profiles (live, parallel)
├── mvnw, mvnw.cmd, .mvn/         Maven wrapper
├── testng_Main.xml               PageFactory examples
├── testng_Test.xml               fluent page object login tests
├── testng_Parallel.xml           everything local, 3 at a time
├── testng_All.xml                every local example
├── docker-compose.yml            Selenium Grid (hub, Chrome, Firefox)
└── src/test/
    ├── java/
    │   ├── config/               Config: -D > env var > config.properties
    │   ├── driver/               DriverFactory: one browser per thread
    │   ├── practice/             PracticeSite: local web server for the practice pages
    │   ├── pageFactoryWithoutAnnotations/
    │   ├── pageObjects/          PageFactory page objects
    │   ├── pageComponents/       reusable UI components
    │   ├── testCases/            tests for the PageFactory page objects
    │   ├── pages/                fluent page objects
    │   ├── tests/                BaseTest and fluent tests
    │   ├── listeners/            TestListener, Retry, AnnotationTransformer
    │   ├── extentreports/        ExtentManager, ExtentTestManager, examples/
    │   └── logs/                 Log, JSErrorLogs
    └── resources/
        ├── config.properties
        ├── log4j2.properties
        ├── extent/spark-config.xml
        └── practice-site/        travel, hrm and store-admin practice pages
docs/                             roadmap, interview prep, execution guide, report
```

## Architecture

```mermaid
flowchart LR
    T[Test class] -->|extends| B[BaseTest]
    B -->|@BeforeMethod| DF[DriverFactory<br/>ThreadLocal WebDriver]
    DF --> C[Config]
    T --> P[Page objects<br/>PageFactory / fluent / components]
    P --> PS[PracticeSite<br/>127.0.0.1]
    B -.->|@Listeners| L[TestListener]
    L --> ETM[ExtentTestManager<br/>ThreadLocal ExtentTest]
    ETM --> EM[ExtentManager<br/>one ExtentReports]
    EM --> R[(target/extent-reports/<br/>extent-report.html)]
    AT[AnnotationTransformer] --> RT[Retry]
```

A test only talks to page objects. `BaseTest` gives it a fresh browser, `TestListener` turns each TestNG event into a report entry, and the report is written once at the end.

## Prerequisites

- JDK 21 or newer (`java -version`). Temurin is a good free choice.
- Chrome, Firefox or Edge. Selenium Manager downloads the matching driver.
- Internet only for the first build (Maven downloads) and for the optional live example.
- Docker, only for the Selenium Grid example.

## Running the tests

All commands run from the `ExtentReports_WithPOM` folder. On Windows use `mvnw.cmd` instead of `./mvnw`.

| What | Command |
|------|---------|
| Every offline example | `./mvnw test` |
| The same, without browser windows | `./mvnw test -Dheadless=true` |
| Another browser | `./mvnw test -Dbrowser=firefox` (or `edge`, `safari`) |
| One class | `./mvnw test -Dtest=LoginTest` |
| One method | `./mvnw test -Dtest=LoginTest#invalidLoginTest_EmptyUser` |
| Only the ExtentReports feature examples (no browser) | `./mvnw test -Dtest=ExtentReportsFeaturesTest` |
| In parallel | `./mvnw test -Pparallel` |
| The live OrangeHRM demo (needs internet) | `./mvnw test -Plive` |
| A TestNG suite file | `./mvnw test-compile exec:exec -Dsuite=testng_Test.xml` |
| On a Selenium Grid | `docker compose up -d` then `./mvnw test -Dgrid.url=http://localhost:4444` |

In an IDE, right-click any test class or `testng_*.xml` file and run it with the TestNG plugin.

## Reports

| Report | Where |
|--------|-------|
| Extent report for the run | `target/extent-reports/extent-report.html` |
| ExtentReports feature examples | `target/extent-reports/examples/*.html` |
| Log file | `target/logs/test-automation.log` |
| Surefire results | `target/surefire-reports/` |

Open the HTML file in a browser. Failed tests carry a screenshot, and retried attempts are tagged `retried`. In GitHub Actions, every job uploads its report as an artifact.

## Configuration

Settings live in `src/test/resources/config.properties`. Any key can be overridden with `-Dkey=value` or an environment variable (upper case, dots as underscores):

| Key | Default | Meaning |
|-----|---------|---------|
| `browser` | `chrome` | `chrome`, `firefox`, `edge` or `safari` |
| `headless` | `false` | Run without a window (`HEADLESS=true` in CI) |
| `grid.url` | empty | Selenium Grid address; empty means a local browser |
| `timeout.seconds` | `10` | Explicit wait for page objects |
| `retry.max` | `1` | Re-runs of a failed test (`0` turns retry off) |
| `extent.report.path` | `target/extent-reports/extent-report.html` | Where the report goes |
| `hrm.live.*` | OrangeHRM demo | URL and the demo login printed on that site |

Real secrets should never go in this file. Pass them as environment variables, for example from GitHub Actions secrets.

## The practice site

The original examples used phptravels.net, the nopCommerce admin demo and the OrangeHRM demo. In December 2026 the first two blocked automated browsers. `practice.PracticeSite` now serves `src/test/resources/practice-site` on `127.0.0.1` from inside the test JVM. The pages keep the old field names, ids and messages, so the page objects barely changed. They also add delays and a disabled button, so the tests have to wait properly. The OrangeHRM example still runs against the real site with `-Plive`.

## Troubleshooting

| Problem | Fix |
|---------|-----|
| `SessionNotCreatedException` | Update the browser, or try `-Dbrowser=firefox`. Selenium Manager needs internet the first time it fetches a driver. |
| Tests time out on a slow machine | `-Dtimeout.seconds=20` |
| `Parameter "suiteXmlFiles" is not supported` | Surefire 3.6+ cannot read testng.xml. Use `exec:exec -Dsuite=...` (see above). |
| A listener runs three times in your own project | The JUnit Platform does two discovery "dry runs". Return early when `testng.mode.dryrun` is `true`, as `TestListener` does. |
| The Grid cannot open the practice pages | The Grid containers need host networking (`docker-compose.yml` uses it), so Linux or Docker Desktop with host networking on. |
| Edge fails to start on Linux CI | See the "Let Edge start" step in `ci.yml`. |
| The live test fails | The public demo may be down or slow; the live CI job never blocks a merge. |

More in [docs/execution-guide.md](docs/execution-guide.md).

## Best practices used here

- Page objects hold locators and actions; tests hold assertions and intent.
- Explicit waits everywhere, implicit wait set to zero, no `Thread.sleep`.
- One browser per test method, kept in a `ThreadLocal`, so tests are independent and can run in parallel.
- Configuration from outside the code; no hard-coded paths, browsers or driver locations.
- Reports and logs are build output in `target/`, never committed.
- Every test asserts something; retries are capped and visible in the report.

## Documentation

- [Learning roadmap](docs/learning-roadmap.md)
- [Interview preparation](docs/interview-prep.md)
- [Enterprise perspective](docs/enterprise-perspective.md)
- [Execution guide (IDE, CI, Docker)](docs/execution-guide.md)
- [Validation report](docs/validation-report.md)
- [Laptop files and other ways](docs/laptop-files.md)
- [Changelog and migration notes](CHANGELOG.md)

## Future enhancements

- WebDriver BiDi console and network listeners (cross-browser replacement for `JSErrorLogs`)
- Shadow DOM, frames, windows and file upload pages on the practice site
- Allure as a second report next to Extent
- Visual checks and accessibility scans

## Credits

The listener, retry and ExtentManager design follows the "Extent Reports with TestNG" tutorial series on [SW Test Academy](https://www.swtestacademy.com/), which this repo was first built from. The practice pages are original, plain pages that keep the field names of the demo sites they replace.

## License

[MIT](LICENSE). Copyright (c) 2026 Logesh.
