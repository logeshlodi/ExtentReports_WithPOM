# ExtentReports with the Page Object Model

[![CI](https://github.com/logeshlodi/learn-extent-reports/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/learn-extent-reports/actions/workflows/ci.yml)
![Java 21 | 25](https://img.shields.io/badge/Java-21%20%7C%2025-blue)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-43B02A)
![TestNG 7.13](https://img.shields.io/badge/TestNG-7.13-orange)
![ExtentReports 5.1](https://img.shields.io/badge/ExtentReports-5.1-purple)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A learning project for UI test automation with **Selenium WebDriver**, **TestNG** and **ExtentReports 5**, built around the **Page Object Model**. It started in 2021 as a practice repo and was modernized in December 2026. It still follows the same learning path, from a bare PageFactory page to a small framework with listeners, retries, reports, parallel runs and a Selenium Grid.

Every browser example runs on a **live public practice site** by default: the [OrangeHRM demo](https://opensource-demo.orangehrmlive.com/), [Sauce Demo](https://www.saucedemo.com/) and [the-internet](https://the-internet.herokuapp.com/). Each one also runs **offline** with `-Dsite=local`: the tests then start a tiny web server with local copies of those pages, same locators, so no website has to be up.

## What you will learn

| # | Topic | Where |
|---|-------|-------|
| 1 | PageFactory with no annotations (fields found by id or name) | `pagefactory/LoginWithoutFindByTest` |
| 2 | PageFactory with `@FindBy` and `How` | `pages/OrangeHrmLoginPage`, `tests/OrangeHrmLoginTest` |
| 3 | Two page objects in one flow, explicit waits | `pages/UpdateProfilePage`, `tests/UpdateProfileTest` |
| 4 | `@FindBys`, `@FindAll`, `@CacheLookup`, `AjaxElementLocatorFactory` | `pages/AdvancedFindByPage` |
| 5 | Page Component Model | `components/MainMenuComponent` |
| 6 | Fluent page objects with a base page | `pages/BasePage`, `pages/SauceDemoLoginPage`, `tests/SauceDemoLoginTest` |
| 7 | Hard and soft assertions (AssertJ) | `tests/SauceDemoLoginTest`, `tests/AdvancedPageFactoryTest` |
| 8 | Data-driven tests with `@DataProvider` | `tests/SauceDemoLoginTest.invalidLoginDataDriven` |
| 9 | ExtentReports 5, feature by feature (no browser) | `reports/examples/ExtentReportsFeaturesTest` |
| 10 | Reporting from a TestNG listener, screenshots on failure | `listeners/TestListener`, `reports/*` |
| 10b | The classic way: reporting from `@BeforeClass`/`@AfterMethod`, no listener; `SkipException` (restored from the old version) | `reports/examples/AfterMethodReportingTest` |
| 11 | Retrying failed tests | `listeners/RetryAnalyzer`, `listeners/AnnotationTransformer` |
| 12 | Configuration from properties, `-D` flags and env vars | `config/Config`, `config.properties` |
| 13 | Thread-safe drivers, headless, cross-browser | `driver/DriverFactory` |
| 14 | Browser console logs | `logs/JsErrorLogUtils`, `pages/JavaScriptErrorPage` |
| 15 | Logging with Log4j 2 | `logs/LogUtils`, `log4j2.properties` |
| 16 | Parallel execution | `-Pparallel`, `suites/parallel.xml` |
| 17 | Selenium Grid in Docker | `docker-compose.yml` |
| 18 | CI with GitHub Actions | `.github/workflows/ci.yml` |
| 19 | Run history from JUnit XML: pass-rate trend, flaky tests, new failures, slowest tests, one Extent page (no browser) | `reports/history/RunHistoryTest`, [docs/report-tools.md](docs/report-tools.md) |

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
learn-extent-reports/            repository root, the Maven project
├── pom.xml                       versions, plugins, profiles (live, parallel)
├── mvnw, mvnw.cmd, .mvn/         Maven wrapper
├── suites/                       TestNG suite files
│   ├── page-factory.xml          PageFactory examples
│   ├── fluent-login.xml          fluent page object login tests
│   ├── parallel.xml              every browser example, 3 at a time
│   └── all.xml                   every example
├── docker-compose.yml            Selenium Grid (hub, Chrome, Firefox)
└── src/test/
    ├── java/io/github/logeshlodi/extentreports/
    │   ├── config/               Config: -D > env var > config.properties
    │   ├── driver/               DriverFactory: one browser per thread
    │   ├── practice/             PracticeSiteServer: live site or local copy, and the local web server
    │   ├── pagefactory/          LoginWithoutFindByTest: PageFactory with no annotations
    │   ├── pages/                page objects: PageFactory (OrangeHRM) and fluent (Sauce Demo)
    │   ├── components/           reusable UI components
    │   ├── tests/                BaseTest and every browser test
    │   ├── listeners/            TestListener, RetryAnalyzer, AnnotationTransformer
    │   ├── reports/              ExtentManager, ExtentTestManager, examples/
    │   └── logs/                 LogUtils, JsErrorLogUtils
    └── resources/
        ├── config.properties
        ├── log4j2.properties
        ├── extent/spark-config.xml
        └── practice-site/        local copies: hrm (OrangeHRM), saucedemo, the-internet
docs/                             roadmap, interview prep, execution guide, report
```

Every Java package sits under `io.github.logeshlodi.extentreports`, so the "Where" column in the table above is relative to `src/test/java/io/github/logeshlodi/extentreports/`.

## Architecture

```mermaid
flowchart LR
    T[Test class] -->|extends| B[BaseTest]
    B -->|@BeforeMethod| DF[DriverFactory<br/>ThreadLocal WebDriver]
    DF --> C[Config]
    T --> P[Page objects<br/>PageFactory / fluent / components]
    P --> PS[PracticeSite<br/>live site or 127.0.0.1 copy]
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
- Internet for the first build (Maven downloads) and for the live practice sites (the default). With `-Dsite=local` the tests run offline.
- Docker, only for the Selenium Grid example.

## Running the tests

All commands run from the `learn-extent-reports` folder. On Windows use `mvnw.cmd` instead of `./mvnw`.

| What | Command |
|------|---------|
| Every example (browser examples on the live sites) | `./mvnw test` |
| The same, offline on the local copies | `./mvnw test -Dsite=local` |
| The same, without browser windows | `./mvnw test -Dheadless=true` |
| Another browser | `./mvnw test -Dbrowser=firefox` (or `edge`, `safari`) |
| One class | `./mvnw test -Dtest=SauceDemoLoginTest` |
| One method | `./mvnw test -Dtest=SauceDemoLoginTest#invalidLoginWithEmptyUsername` |
| Only the ExtentReports feature examples (no browser) | `./mvnw test -Dtest=ExtentReportsFeaturesTest` |
| The `@AfterMethod` reporting example, with its deliberate failure | `./mvnw test -Dtest=AfterMethodReportingTest -Dgroups=learning-failures` |
| In parallel | `./mvnw test -Pparallel` |
| Only the browser examples, on the live sites | `./mvnw test -Plive` |
| A TestNG suite file | `./mvnw test-compile exec:exec -Dsuite=suites/fluent-login.xml` (offline: `SITE=local ./mvnw ...`) |
| On a Selenium Grid | `docker compose up -d` then `./mvnw test -Dgrid.url=http://localhost:4444` |

In an IDE, right-click any test class or `suites/*.xml` file and run it with the TestNG plugin.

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
| `site` | `live` | `live` = the public practice sites; `local` = the local copies on 127.0.0.1 (CI's fast jobs set `SITE=local`) |
| `hrm.*`, `sauce.*`, `jserror.url` | the live sites | URL and the demo login each site prints on its own login page |

Real secrets should never go in this file. Pass them as environment variables, for example from GitHub Actions secrets.

## The practice sites

The original examples used phptravels.net, the nopCommerce admin demo and the OrangeHRM demo. The first two now block automated browsers, so in December 2026 their examples moved to similar, well-known practice sites (checked from GitHub Actions):

| Example | Was | Now (live) | Local copy (`-Dsite=local`) |
|---------|-----|------------|-----------------------------|
| `LoginWithoutFindByTest` | OrangeHRM demo (live) and a local HRM page | [OrangeHRM demo](https://opensource-demo.orangehrmlive.com/) login, Admin / admin123 | `hrm/auth/login.html` |
| `OrangeHrmLoginTest` (login, wrong password) | phptravels.net, then a local copy | OrangeHRM demo login | `hrm/auth/login.html` |
| `UpdateProfileTest` | phptravels "My Profile" (phone, city) | OrangeHRM My Info > Contact Details (mobile, city) | `hrm/pim/contactDetails.html` |
| `AdvancedPageFactoryTest` | phptravels account menu and profile | OrangeHRM side menu (`MainMenuComponent`) and Contact Details | `hrm/dashboard`, `hrm/pim` |
| `SauceDemoLoginTest` (fluent, data-driven) | nopCommerce admin demo, then a local copy | [Sauce Demo](https://www.saucedemo.com/) login, standard_user / secret_sauce | `saucedemo/` |
| `SauceDemoLoginTest.consoleErrorWhenPageScriptFails` | nopCommerce console message | [the-internet's JavaScript error page](https://the-internet.herokuapp.com/javascript_error) | `the-internet/javascript_error.html` |

`practice.PracticeSiteServer.page(...)` picks the live URL from `config.properties`, or, with `site=local`, the local copy that `PracticeSiteServer` serves from `src/test/resources/practice-site` on `127.0.0.1` inside the test JVM. The local copies keep the live pages' structure, locators and messages, and add the same kind of delays (a loader, a sliding menu), so the tests have to wait properly either way. The OrangeHRM demo is shared and resets itself; `UpdateProfileTest` saves plain practice values there.

## Troubleshooting

| Problem | Fix |
|---------|-----|
| `SessionNotCreatedException` | Update the browser, or try `-Dbrowser=firefox`. Selenium Manager needs internet the first time it fetches a driver. |
| Tests time out on a slow machine | `-Dtimeout.seconds=20` |
| `Parameter "suiteXmlFiles" is not supported` | Surefire 3.6+ cannot read testng.xml. Use `exec:exec -Dsuite=...` (see above). |
| A listener runs three times in your own project | The JUnit Platform does two discovery "dry runs". Return early when `testng.mode.dryrun` is `true`, as `TestListener` does. |
| The Grid cannot open the local copies | The Grid containers need host networking (`docker-compose.yml` uses it), so Linux or Docker Desktop with host networking on. |
| Edge fails to start on Linux CI | See the "Let Edge start" step in `ci.yml`. |
| A live test fails | The public site may be down, slow or changed; run it on the local copy (`-Dsite=local`) to tell your code from the site. The live CI job never blocks a merge. |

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
- [Enterprise notes](docs/enterprise-notes.md)
- [Execution guide (IDE, CI, Docker)](docs/execution-guide.md)
- [Validation report](docs/validation-report.md)
- [Laptop files and other ways](docs/laptop-files.md)
- [Changelog and migration notes](CHANGELOG.md)

## Future enhancements

- WebDriver BiDi console and network listeners (cross-browser replacement for `JsErrorLogUtils`)
- Shadow DOM, frames, windows and file upload pages on the practice site
- Allure as a second report next to Extent
- Visual checks and accessibility scans

## Credits

The listener, retry and ExtentManager design follows the "Extent Reports with TestNG" tutorial series on [SW Test Academy](https://www.swtestacademy.com/), which this repo was first built from. The local copies are plain pages written for this repo that keep the structure and messages of the OrangeHRM demo, Sauce Demo (Sauce Labs) and the-internet (Dave Haeffner, kept by Sauce Labs), the public practice sites the examples use.

## License

[MIT](LICENSE). Copyright (c) 2026 Logesh.
