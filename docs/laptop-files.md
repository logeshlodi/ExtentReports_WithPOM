# Laptop files (December 2026)

The uncommitted work from an old laptop clone was pushed to the `laptop-files` branch as one
commit (`9f94a2c`, 23 files, old `ExtentReports_WithPOM/` subfolder layout). This page records
what was in it and where each part went, so nothing is lost.

## What was in the commit

| Laptop file | What it is | Where it went |
|-------------|------------|---------------|
| `pom.xml` | An edited older pom | Compared with the modernized `pom.xml`, see below. Nothing needed to change. |
| `.classpath`, `.project`, `.settings/*` (6 files) | Eclipse settings | Not committed: your IDE re-creates them from `pom.xml`. Already in `.gitignore`. |
| `extent-reports/extent-report.html` | An Extent report from a local run | Not committed: run output. CI publishes a fresh report as an artifact. |
| `test-output/` (15 files) | TestNG reports from a local run | Not committed: run output. |

No Java code, suites, test data or docs changed in the laptop commit.

## The laptop pom next to the modernized pom

| Laptop pom | Modernized pom |
|------------|----------------|
| Java 25 `source`/`target` | `maven.compiler.release` 21; CI also builds and runs on Java 25 |
| Selenium 4.27.0, TestNG 7.10.2, Log4j 2.24.2, ExtentReports 5.1.1, Surefire 3.3.1 | Selenium 4.55.0, TestNG 7.13.0, Log4j 2.26.1 (BOM), ExtentReports 5.1.2, Surefire 3.7.0 with the TestNG engine |
| Log4j in compile scope | Test scope: all code is test code here |
| `poi-ooxml` 5.3.0 | Not added: no example reads Excel yet. Add it (current version) together with the first Excel data-driven example. |
| WebDriverManager 5.9.2 | Not added: Selenium Manager, built into Selenium 4.6+, downloads the driver. See "Two ways to get a driver" below. |

## More ways: two ways to get a driver

The laptop pom brought back WebDriverManager. Both ways work; this repo uses the first.

1. **Selenium Manager (used here).** `new ChromeDriver()` finds or downloads the matching driver
   and, if needed, the browser. No extra dependency, no setup line. See `driver/DriverFactory`
   (roadmap step 15).
2. **WebDriverManager (laptop pom).** Add `io.github.bonigarcia:webdrivermanager` and call
   `WebDriverManager.chromedriver().setup();` before `new ChromeDriver()`. Still useful when you
   need its extras, for example `WebDriverManager.chromedriver().browserInDocker()` or
   resolving a driver for a browser version that is not installed.

Interview angle: be ready to say why Selenium Manager made WebDriverManager optional, and when
you would still pick WebDriverManager.

## Restored from the old version (December 28, 2026)

A second check compared the last version before the modernization, the `laptop-files` branch and
the old `feature-9` branch (2022) with `main`, scenario by scenario.

| Old item | Now |
|----------|-----|
| `feature-9`: `softwareTestingMaterial/ExtentReportsClass` (Extent 2 API, pass/fail/skip logged from `@AfterMethod`, `extent-config.xml`) | Restored as `reports/examples/AfterMethodReportingTest`, written for ExtentReports 5; `spark-config.xml` replaces `extent-config.xml` |
| `testng_Main.xml`, `feature-9` `testngPageObject.xml` | `suites/page-factory.xml` |
| `testng_Test.xml` (listeners + `LoginTest`) | `suites/fluent-login.xml` (`TestListener` now comes from `@Listeners` on `BaseTest`) |
| `feature-9` `testng.xml` (listed the page classes, which have no tests) and the n11.com `LoginTests` | Not restored: nothing to run; the same login scenarios are in `tests/SauceDemoLoginTest` |
| `src/test/resource/extent.properties` (`extent.reporter.spark.*`) | Not restored: it configures the extentreports-testng-adapter, which was never a dependency, so the file was never read |
