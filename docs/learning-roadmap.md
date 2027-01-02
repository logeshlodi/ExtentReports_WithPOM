# Learning roadmap

New here? The [beginner kit](learning/start-here.md) explains these steps in plain English, in four
chapters with a [cricket worked example](learning/worked-example-cricket.md), and gives a
[learning order](learning/README.md).

Work through the steps in order. Each one names the files to read, the command to run and a small exercise. Every command runs from the repository root.

## Stage 0: the worked example

**0. A cricket test run and its report.** Run `./mvnw test -Dtest='io.github.logeshlodi.extentreports.reports.cricket.**'` and open `target/extent-reports/examples/00-cricket-test-run.html`. Read `reports/cricket/CricketTestRun` and [the worked example](learning/worked-example-cricket.md): passes, a failure with its reason and steps, a skip, categories, authors and devices. No browser needed.
*Try:* the three "break it on purpose" changes at the end of the worked example.

## Stage 1: setup

**1. Install and build.** Install JDK 21+ and one browser. Run `./mvnw -v`, then `./mvnw test -Dheadless=true`. All tests should pass. Browser examples open the live practice sites; add `-Dsite=local` to use the local copies offline.
*Try:* open `target/extent-reports/extent-report.html` and find each test.

**2. Project setup.** Read `pom.xml` top to bottom: versions in `<properties>`, test-scoped dependencies, Surefire's `<groups>` and the `live` and `parallel` profiles.
*Try:* change `retry.max` in `config.properties` to `0` and run again.

## Stage 2: Selenium and page objects

**3. Locators and PageFactory basics.** Read `pagefactory/LoginWithoutFindByTest`. With no annotation, PageFactory matches a field to an element whose id or name is the field's name.
*Try:* rename `btnLogin` to `loginButton` and watch the test fail. That is why real page objects use `@FindBy`.

**4. `@FindBy` page objects.** Read `pages/OrangeHrmLoginPage` and `tests/OrangeHrmLoginTest`. Note the two ways to write a locator (`how`/`using` and the short form).
*Try:* add a `@FindBy(id = "login-error")` field and an `errorText()` method, then use it in `loginWithWrongPassword`.

**5. Waits.** Read `tests/UpdateProfileTest`. The Update Profile button is disabled for 0.8 s, so the test waits for it to be clickable.
*Try:* remove the wait and run it a few times. Then read why `Thread.sleep` was removed from the old code.

**6. Advanced PageFactory.** Read `pages/AdvancedFindByPage`: `@FindBys`, `@FindAll`, `@CacheLookup` and `AjaxElementLocatorFactory`.

**7. Page Component Model.** Read `components/MainMenuComponent` (OrangeHRM's side menu). A component is found from its own root element, so its locators can't match the rest of the page.
*Try:* write a `ProfileForm` component for the profile page.

**8. Fluent page objects.** Read `pages/BasePage`, `pages/SauceDemoLoginPage` and `tests/SauceDemoLoginTest`. Every method returns a page, so a test reads as one sentence.

**9. Assertions.** Hard assertions stop at the first failure (`assertThat`). Soft assertions (`SoftAssertions`) collect all failures, as in `AdvancedPageFactoryTest`.

**10. Data-driven tests.** Read `invalidLoginDataDriven` and its `@DataProvider`.
*Try:* add a row, and see it appear in the report with its values in the name.

## Stage 3: reporting and the framework

**11. ExtentReports, one feature at a time.** Run `./mvnw test -Dtest=ExtentReportsFeaturesTest` and open each file in `target/extent-reports/examples/` next to its test method.

**12. Reporting from a listener.** Read `listeners/TestListener`, `reports/ExtentManager` and `reports/ExtentTestManager`. Tests never call ExtentReports themselves.

**13. Retry.** Read `listeners/RetryAnalyzer` and `listeners/AnnotationTransformer`.
*Try:* make a test fail on its first run only (a static counter) and look for the `retried` tag in the report.

**14. Configuration.** Read `config/Config`. Run `./mvnw test -Dbrowser=firefox` and `HEADLESS=true ./mvnw test`.

**15. Drivers.** Read `driver/DriverFactory`: ThreadLocal, options per browser, headless, Grid, and why there is no `System.setProperty("webdriver.chrome.driver", ...)`.
*Another way:* your laptop pom used WebDriverManager instead of Selenium Manager; [laptop-files.md](laptop-files.md#more-ways-two-ways-to-get-a-driver) compares the two.

**16. Logging.** Read `logs/LogUtils`, `log4j2.properties` and `target/logs/test-automation.log`. Read `logs/JsErrorLogUtils` for browser console logs.

## Stage 4: scale and delivery

**17. Parallel execution.** Run `./mvnw test -Pparallel` and then `./mvnw test-compile exec:exec -Dsuite=suites/parallel.xml`. Compare the timings, and read why ThreadLocal makes this safe.

**18. Selenium Grid.** Run `docker compose up -d`, open `http://localhost:4444/ui`, then `./mvnw test -Dgrid.url=http://localhost:4444 -Dbrowser=firefox`.

**19. CI/CD.** Read `.github/workflows/ci.yml`: the matrix (OS, Java, browser), the parallel, Grid and live jobs, and the report artifacts.

**20. Run history.** Run `./mvnw test -Dtest=RunHistoryTest` and open `target/extent-reports/examples/19-run-history.html`. Read `reports/history/RunHistory` (JUnit XML in, trend, flaky tests, new failures and slowest tests out) and `HistoryReport`, then [report-tools.md](report-tools.md) for how Allure, Ortoni Report and others do the same.
*Try:* add a `run-4.xml` where `payByCard` passes, and check whether it is still called flaky.

**21. Best practices and interviews.** Read [enterprise-notes.md](enterprise-notes.md) and work through [interview-prep.md](interview-prep.md).

## Ideas for practice after the roadmap

- Add a practice page with an iframe, a new window and an alert, plus page objects and tests for each.
- Add a `ProductsPage` with a table and write a component for table rows.
- Replace `JsErrorLogUtils` with a WebDriver BiDi log listener that works in Firefox too.
- Add Allure next to Extent and compare the two reports.
