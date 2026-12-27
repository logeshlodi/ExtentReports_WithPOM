# Validation report

Modernization of ExtentReports_WithPOM, December 2026. Every number here comes from the GitHub Actions runs on the three modernization pull requests.

> Class, package and suite file names below are the ones used at the time of this report. They were renamed later to the shared naming convention; the CHANGELOG's Unreleased entry maps each old name to its new one.

## Executive summary

| Area | Before (Apr 2024) | After | Notes |
|------|------------------:|------:|-------|
| **Overall** | **38/100** | **88/100** | Runs anywhere with one command; every example asserts something |
| Learning quality | 55 | 90 | Same path kept, 13 ExtentReports feature examples, components, data-driven, parallel, Grid |
| Enterprise readiness | 30 | 85 | Config outside code, ThreadLocal drivers, CI matrix, Grid, Dependabot |
| Interview readiness | 35 | 90 | Q&A per topic, real scenarios from this repo's own bugs |
| Code quality | 40 | 88 | No static page state, no sleeps, no dead code; `-Xlint:all` clean |
| Maintainability | 35 | 85 | Versions in one place, wrapper, offline practice site |
| Documentation | 0 | 90 | No README before; now README plus five guides |

What still holds the score back: the practice pages are simpler than real apps, and there is no visual or accessibility testing.

## What was run

| Check | Result |
|-------|--------|
| Compile on Java 21 and 25 with `-Xlint:all` | Pass, no warnings in project code |
| Offline tests, Linux, Chrome, Java 25 | 26 test runs pass |
| Offline tests, Linux, Chrome, Java 21 | Pass |
| Offline tests, Windows, Chrome, Java 25 | Pass |
| Offline tests, Linux, Firefox and Edge | Pass |
| Parallel (Surefire profile and `testng_Parallel.xml`) | Pass |
| Selenium Grid in Docker, Chrome and Firefox | Pass |
| Suite files through `exec:exec` | Pass |
| Live OrangeHRM demo (`-Plive`) | Pass on Dec 23, 2026 |
| ExtentReports feature examples (no browser) | 13 of 13 pass, also run in this sandbox |
| Retry and listener behaviour | Checked with a throwaway flaky test: the failed attempt is tagged `retried`, the final status is right |

## Live sites check (December 27, 2026)

Before this check only `loginLiveOrangeHrm` ran on a live site; every other browser example ran only
against local copies of phptravels and the nopCommerce admin demo, which block automated browsers.
Now every browser example runs on a live practice site by default (see the README's "The practice
sites" table), and on a local copy of that page with `-Dsite=local`.

| Check | Result |
|-------|--------|
| Live job, `./mvnw verify -Plive` (run 52097594606) | 14 test runs (11 methods, the data-driven one with 3 rows): 14 passed, 0 failed, 0 skipped |
| Live job, `testng_All.xml` through `exec:exec` | 27 passed (13 feature examples + 14 browser runs), 0 failed, 0 skipped |
| Local copies (`SITE=local`): matrix, parallel, Grid | Pass |

Two live runs before that one failed on the sites themselves: once the OrangeHRM demo did not
answer for a few minutes (page load timeouts), and once a save showed "Mobile: Should not exceed 25
characters", which found a real bug: `clear()` does not reach Vue, so the number was typed after
the old one. `UpdateProfileObjects` now deletes with key presses, and `UpdateProfile` puts the
form's validation errors in the report when a save fails.

Not validated: Safari (needs macOS; the code path is there), and running the Grid with Docker Desktop's host networking on Windows or macOS.

## File-by-file review

| File | Purpose | Problems found | Changes and why | Impact | Breaking |
|------|---------|----------------|-----------------|--------|----------|
| `pom.xml` | Build | groupId `allurereportexample`; Surefire pointed at a missing `TestNG.xml`; Java 11; old versions; log4j-api test scope but core compile scope | New coordinates, Java 21 release, current versions, Log4j BOM + SLF4J bridge, AssertJ, testng-engine, groups `local`/`live`, `parallel` profile, exec plugin for suites, enforcer | `./mvnw test` works | Yes: suites run via `exec:exec` |
| `.classpath`, `.project`, `.settings/` | Eclipse | Absolute `D:/Automation Dependency/...` jar paths | Removed, ignored; Eclipse rebuilds them from the pom | Imports on any machine | No |
| `test-output/`, `extent-reports/extent-report.html`, `chromedriver.log` | Build output | Committed 2022 output | Removed, ignored | Cleaner repo | No |
| `.gitignore` | Ignore rules | Only `/target/` | Reports, logs, IDE and OS files | No accidental commits | No |
| `testng_Main.xml`, `testng_Test.xml` | Suites | Pointed at `src/main` classes; listener duplicated with @Listeners | Kept; local group; transformer only | Still IDE-runnable | No |
| `testng_All.xml`, `testng_Parallel.xml` | Suites | (new) | Whole local set; parallel demo | | |
| `src/test/resource/` | Resources | Folder name missing "s", so `log4j2.properties` was never loaded | Moved to `src/test/resources` | Logging config actually applies | No |
| `extent.properties` | Adapter config | For the ExtentReports TestNG adapter, not used | Removed | | No |
| `log4j2.properties` | Logging | Log file outside `target/` | File under `target/logs`, Selenium at WARN | | No |
| `pageFactoryWithoutAnnotations/LoginWithoutFindBy` | No-annotation PageFactory | Static fields; 300 s implicit wait; never clicked or asserted; dead site field | Instance fields, local HRM page with `btnLogin` id, assertion, live OrangeHRM variant | Teaches the rule and its risk | No |
| `pageObjects/LoginPageObjects` | `@FindBy` page | `public static` fields; commented-out code | Private instance fields, constructor init, `login()` action, both `@FindBy` styles | Parallel-safe | Yes: `new LoginPageObjects(driver)` |
| `pageObjects/UpdateProfileObjects` | `@FindBy` page | Same; commented-out code | Same, plus message element | | Yes |
| `testCases/LoginTestCase` | Test | phptravels blocks bots; `Thread.sleep`; no assertion; Firefox hard-coded | Local travel page, waits, assertions, negative test, extends `BaseTest` | Runs everywhere | No |
| `testCases/UpdateProfile` | Test | Same, plus `sleep(5000)` | Same; waits for the delayed button | | No |
| `pages/BasePage` | Fluent base | 20 s wait hard-coded; public fields | Timeout from config; protected; clickable wait for clicks | | No |
| `pages/LoginPage` | Fluent page | nopCommerce demo blocks bots; `verifyLogError` did nothing; TestNG Assert | Local store-admin page; real console check (Chrome); `verifyOnLoginPage`; AssertJ | Tests prove something | No |
| `tests/BaseTest` | Lifecycle | Constructor opened and quit Chrome; browser per class; Firefox only; page in a field | Browser per method from DriverFactory, `@Listeners`, `loginPage()` method | Independent, parallel-safe | Yes: `loginPage()` |
| `tests/LoginTest` | Fluent tests | `Method` param + `startTest`; descriptions copied wrong | Listener reports; fixed descriptions; data-driven test | | Yes: no `Method` param |
| `listeners/TestListener` | Reporting | Extended BaseTest (opened a browser); skip not logged | Plain listener; dry-run guard; categories, device, screenshots, retried tag, parameters in names | Accurate report | No |
| `listeners/Retry` | Retry | Screenshot duplicated the listener's; fixed count | Count from config; logging only | | No |
| `listeners/AnnotationTransformer` | Retry wiring | Overrode a test's own analyzer | Only sets the default | | No |
| `extentreports/ExtentManager` | Report | New Spark reporter on every call | Lazy holder singleton, config, system info, `target/` path | One report | Yes: path |
| `extentreports/ExtentTestManager` | Current test | HashMap + deprecated `Thread.getId()` | ThreadLocal | Thread-safe | No |
| `logs/Log` | Logging | Field named like the class | Renamed; `error(msg, throwable)` | | No |
| `logs/JSErrorLogs` | Console logs | Only worked on Chrome without saying so | `isSupported`; Chrome logging prefs set in DriverFactory | | No |
| `config/Config`, `driver/DriverFactory`, `practice/PracticeSite` | Framework | (new) | See README | | |
| `pageComponents/AccountMenu`, `pageObjects/AdvancedFindByObjects`, `testCases/AdvancedPageFactoryTest`, `extentreports/examples/*` | Examples | (new) | Phase 2 topics | | |
| `docker-compose.yml`, `.github/*`, docs | Infra and docs | None existed | CI, Dependabot, templates, guides | | |

## Dependency report

| Dependency | Before | After |
|------------|--------|-------|
| Selenium | 4.19.1 | 4.55.0 |
| TestNG | 7.9.0 | 7.13.0 |
| ExtentReports | 5.0.8 | 5.1.2 |
| Log4j API / Core | 2.26.1 | 2.26.1 (via BOM), plus `log4j-slf4j2-impl` |
| AssertJ | none | 3.27.7 |
| testng-engine (JUnit Platform) | none | 1.1.0 |
| Surefire | 3.0.0-M5 | 3.7.0 |
| Compiler plugin | unversioned | 3.16.0 |
| Enforcer / exec plugins | none | 3.7.0 / 3.8.0 |
| Maven | whatever was installed | 3.10.3 via wrapper |

Removed: no dependency was unused, but driver paths and `System.setProperty` calls are gone in favour of Selenium Manager. Deprecated: `org.testng.Assert` (TestNG 7.13), `Thread.getId()`. Considered: Allure (future list).

## Code quality report

- **Duplicate code:** the two PageFactory tests shared login code; it is now `LoginPageObjects.login()`.
- **Complexity:** every class is small; the biggest is `TestListener` at about 120 lines.
- **Naming:** original class names kept for the learning path (for example `testCases.UpdateProfile`). New code follows Java conventions.
- **Test quality:** 3 of the 7 old tests asserted a result (the other four only clicked or typed); every test now asserts. One real bug (shared page field under a parallel data provider) was caught by CI and fixed.
- **Coverage:** login (valid, empty, wrong password, bad email, data-driven), profile update, menu component, five PageFactory annotation styles, 13 report features.

## Compatibility report

| Item | Supported |
|------|-----------|
| Java | 21 and newer (tested on 21 and 25) |
| Maven | 3.9+ (wrapper uses 3.10.3) |
| Gradle | not used |
| Node | not used |
| Browsers | Chrome, Firefox, Edge (tested); Safari (code path only) |
| OS | Linux and Windows (tested); macOS expected to work |
| Grid | Selenium Grid 4.55 (Docker) |

## Risk report

| Level | Item | Mitigation |
|-------|------|------------|
| High | The live OrangeHRM demo can change or go away | Separate `live` group and CI job that never blocks merges |
| Medium | Practice pages are simpler than real apps | Clearly labelled; add frames, windows and tables next |
| Medium | Retry can hide flaky tests | Capped at 1, tagged `retried` in the report |
| Low | Host-network Grid needs Linux or a recent Docker Desktop | Documented; CI covers it |
| Low | Base64 screenshots make reports large | Only taken on failure |

## Future improvements

- **High:** frames, windows, alerts, tables, Shadow DOM and file upload pages with examples; WebDriver BiDi logs.
- **Medium:** Allure next to Extent; merge shard reports from CI with the JSON archive; per-class loggers.
- **Nice to have:** visual comparison, accessibility scans, a GitHub Pages copy of the latest report.
