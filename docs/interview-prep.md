# Interview preparation

Questions grouped by topic, from beginner to advanced, with short answers. The answers point to the code in this repo so you can show, not just tell.

---

## How to explain this repo in an interview

**Two-minute answer**

"This is my Selenium and ExtentReports learning project, built around the Page Object Model. It started in 2021 as a practice repo, and I modernized it in December 2026 while keeping the same learning path. It runs on Java 21 or newer (CI on 21 and 25), Selenium 4.55.0, TestNG 7.13.0 on Surefire 3.7.0 through the JUnit Platform, ExtentReports 5.1.2, AssertJ 3.27.7 and Log4j 2.26.1, with the Maven wrapper. The code sits under `src/test/java/io/github/logeshlodi/extentreports`, split by role: `pages`, `components`, `tests`, `listeners`, `reports`, `driver` and `config`. Every browser example runs on a live practice site (OrangeHRM demo, Sauce Demo, the-internet) by default, and offline with `-Dsite=local` against local copies served inside the test JVM. GitHub Actions runs an OS, Java and browser matrix on the local copies, a parallel job, a Selenium Grid job in Docker, and a separate live-sites job. It shows that I build reports a team can trust: every result, retry and failure screenshot ends up in one HTML file."

**Design choices and why**

- **`listeners/TestListener` writes the report**, not the tests. Each TestNG event becomes an Extent entry, with a screenshot on failure. Tests stay clean; the cost is that report logic is hidden from a reader of one test. `reports/examples/AfterMethodReportingTest` shows the classic no-listener way next to it.
- **`ThreadLocal` in `driver/DriverFactory` and `reports/ExtentTestManager`.** Each thread gets its own browser and its own report entry, so `-Pparallel` is safe. The old version used a plain map keyed by `Thread.getId()`.
- **One `ExtentReports` in `reports/ExtentManager`**, created once in a holder class. The old version attached a new reporter on every call.
- **`listeners/RetryAnalyzer` capped by `retry.max`** (default 1), and the failed attempt is tagged `retried`. A retry can hide a flaky test, so the report makes it visible.
- **`config/Config`**: a `-D` flag beats an environment variable, which beats `config.properties`. CI can override any key without editing a file.

**One problem I solved**

- **Situation:** a live CI run failed on the OrangeHRM demo with "Mobile: Should not exceed 25 characters".
- **Task:** decide whether the site or my test was wrong.
- **Action:** I found that `clear()` empties the input without telling Vue, so the new number was typed after the old one. `pages/UpdateProfilePage` now deletes with `Keys.END` and back-space key presses, and `UpdateProfileTest` puts the form's validation errors in the report when a save fails.
- **Result:** the validation report records the next live run: 14 test runs, 14 passed, 0 failed, 0 skipped.

**Follow-up questions to expect**

- *How do you run it without the internet?* `./mvnw test -Dsite=local`; `practice/PracticeSiteServer` serves copies with the same locators and delays. [README]
- *Why `By` fields in one page and PageFactory in another?* To compare them: `SauceDemoLoginPage` uses explicit `By` fields, `OrangeHrmLoginPage` uses `@FindBy`. [`pages/`]
- *How do you run on a Grid?* `docker compose up -d`, then `./mvnw test -Dgrid.url=http://localhost:4444`. [`docker-compose.yml`, `DriverFactory`]
- *How do you spot flaky tests across runs?* Lesson 19 reads JUnit XML from several runs and reports the pass-rate trend, flaky tests and new failures. [`reports/history/RunHistoryTest`]
- *Why AssertJ instead of TestNG's `Assert`?* TestNG 7.13 deprecates its own `Assert`, and AssertJ adds soft assertions. [`tests/SauceDemoLoginTest`]

**If they ask what you would improve**

- WebDriver BiDi console and network listeners, as a cross-browser replacement for `JsErrorLogUtils`.
- Allure as a second report next to Extent, and merged shard reports from CI.
- Visual comparison, accessibility scans and a GitHub Pages copy of the latest report.

---

## 0. The worked example: a cricket test run and its report

- **B: Walk me through one report you built.** "A small cricket test run: it checks a scorer's batting
  card and an over, and writes each check as one Extent entry with a category (smoke, batting or bowling),
  an author and a device. The over is one node per ball. One strike rate on the card is wrong, so that
  entry fails with a reason anyone can read: 'Scorer wrote 84.0, but 31 x 100 / 37 = 83.8'."
  (`reports/cricket/CricketTestRun`)
- **B: Why is the strike rate tested without a report?** It is a rule, not something only a report can
  show. A plain TestNG test with a `@DataProvider` over a CSV file checks it in milliseconds. (`StrikeRateTest`)
- **I: The report must show a failure, but the build must stay green. How?** The TestNG test checks that
  the report caught the mistake: `getStats()` shows 8 passed, 1 failed, 1 skipped, and the failed entry's
  logs hold the steps and the reason. If the mistake were missed, that test would fail. (`CricketTestRunTest`)
- **I: How do you test a report?** Read it back: `extent.getReport().getTestList()` gives every entry with
  its name, status, logs, children and tags, and the HTML file can be checked for the text a reader must see.

---

## 1. Page Object Model and PageFactory

**Beginner**
- *What is the Page Object Model?* A class per page (or part of a page) that holds its locators and the actions a user can take there. Tests call those actions and hold the assertions. When the UI changes, you fix one class instead of every test.
- *What does `PageFactory.initElements` do?* It fills each `WebElement` field with a proxy. The element is looked up each time the field is used, not when the page is created.
- *What happens to a field with no `@FindBy`?* PageFactory looks for an element whose id or name equals the field name (`LoginWithoutFindByTest`).

**Intermediate**
- *`@FindBys` vs `@FindAll`?* `@FindBys` chains locators (AND: inside the first, find the second). `@FindAll` returns elements matching any locator (OR). An element matching two locators comes back twice, which this repo's example shows.
- *When is `@CacheLookup` dangerous?* When the element can be re-rendered. The cached reference goes stale and throws `StaleElementReferenceException`.
- *Why were the static fields in the old page objects a bug?* Static fields are shared by every instance and thread, so parallel tests overwrite each other's elements.
- *PageFactory or plain `By` fields?* `By` fields (as in `pages/SauceDemoLoginPage`) are explicit and work well with explicit waits. PageFactory is shorter, but its proxies hide when lookups happen. Selenium's docs no longer push PageFactory, so many teams prefer `By`.

**Advanced**
- *What is the Page Component Model?* Splitting reusable widgets (menus, tables, dialogs) into classes scoped to a root element (`components/MainMenuComponent`). Pages compose components.
- *Fluent page objects: pros and cons?* Readable chains and discoverability. But methods must return the right page after navigation, and very long chains hide where a failure happened.
- *Should page objects assert?* Keep business assertions in tests. Small "am I on the right page" checks inside page objects are a common compromise (`verifyOnLoginPage`).

**Common mistakes:** locators in tests, page objects that return `WebElement`s for tests to click, one giant `BasePage` with every helper, static drivers.

---

## 2. Waits and synchronization

- *Implicit vs explicit wait?* Implicit applies to every `findElement`. Explicit (`WebDriverWait`) waits for a condition on one element. Mixing them makes timeouts add up unpredictably, so `DriverFactory` sets the implicit wait to zero.
- *Why not `Thread.sleep`?* It always waits the full time and still fails if the page is slower. Waits return as soon as the condition holds.
- *`visibilityOf` vs `elementToBeClickable`?* Clickable also checks enabled. The Update Profile button in this repo is visible but disabled at first.
- *What does `AjaxElementLocatorFactory` wait for?* Presence in the DOM only, not visibility or clickability.

---

## 3. TestNG

**Beginner**
- *Annotation order?* `@BeforeSuite` > `@BeforeTest` > `@BeforeClass` > `@BeforeMethod` > `@Test` > `@AfterMethod` > `@AfterClass` > `@AfterTest` > `@AfterSuite`.
- *What are groups for?* Selecting tests (`local`, `live` here) without editing suites.
- *What is `priority`?* Order of methods within a class. Lower runs first; it doesn't make tests depend on each other.

**Intermediate**
- *`alwaysRun = true` on `@BeforeMethod`?* Without it, group filtering can skip setup that the tests need.
- *Data providers?* A method returning `Object[][]`; each row runs the test once. `parallel = true` runs rows concurrently.
- *Listeners?* `ITestListener` (test events), `ISuiteListener`, `IAnnotationTransformer` (changes annotations before the run), `IRetryAnalyzer`. Attach with `@Listeners`, testng.xml, the command line or ServiceLoader.

**Advanced**
- *Why can't `IAnnotationTransformer` go in `@Listeners`?* It must run before TestNG reads the annotations, so it is registered in the suite XML or as a runner parameter (see `pom.xml`).
- *How does retry show up in results?* The failed attempt is marked SKIP with `wasRetried() == true`, and the final attempt carries the real result. `TestListener` tags the retried attempt.
- *Why did Surefire 3.6 drop `suiteXmlFiles`?* TestNG now runs on the JUnit Platform (`testng-engine`), which selects tests by class, package and group, not XML. This repo keeps the XML suites for IDEs and `exec:exec`.
- *Gotcha: listeners firing three times?* The JUnit Platform does discovery dry runs. Check `testng.mode.dryrun`.

---

## 4. ExtentReports

**Beginner**
- *Main classes?* `ExtentReports` (the report), `ExtentTest` (an entry), reporters such as `ExtentSparkReporter` (HTML) and `JsonFormatter`.
- *When is the HTML written?* On `flush()`. Forget it and there is no report.
- *Statuses?* INFO, PASS, WARNING, SKIP, FAIL. A test takes the most severe one logged.

**Intermediate**
- *How do you add a screenshot?* `MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build()` passed to `fail(...)`. Base64 keeps one portable file; file paths keep the HTML small but must be shipped with it.
- *Nodes?* Child entries for steps or data rows (`createNode`). BDD keywords use `GherkinKeyword`.
- *Categories, authors, devices?* Tags that get their own filter pages in Spark.
- *How do you make reporting thread-safe?* One shared `ExtentReports` (singleton) and a `ThreadLocal<ExtentTest>` for the current entry (`ExtentTestManager`).

**Advanced**
- *How would you merge reports from parallel CI shards?* Each shard writes JSON with `JsonFormatter`; a final step calls `createDomainFromJsonArchive` for each and flushes one Spark report (example 12).
- *How do you keep retries from cluttering the report?* `keepLastRetryOnly(true)`, or tag them as this repo does so flakiness stays visible.
- *How do you find flaky tests?* Keep results from many runs (JUnit XML is enough) and look for tests that flip between pass and fail; a test that always passed and fails now is a new failure, a different case (lesson 19, `RunHistory`).
- *Why read results after the run instead of reporting from the test?* The tests stay free of reporting code, any tool's output can feed the report, and a report can be rebuilt without running again.
- *Extent vs Allure?* Extent is a library you drive from code: simple, one HTML file. Allure collects results through adapters and builds a richer report with history and trends, but needs its CLI or plugin to generate.

---

## 5. Framework design and parallel runs

- *Why `ThreadLocal<WebDriver>`?* Each thread gets its own browser, so parallel tests can't touch each other's driver.
- *Browser per method or per class?* Per method isolates tests and allows method-level parallelism, at the cost of start-up time. Per class is faster but leaks state between tests.
- *What makes a test parallel-safe?* No shared mutable state (static fields, shared test data, one user account), its own browser, and independent data.
- *Are instance fields safe in parallel?* Not always. TestNG uses one instance of a test class for all its methods and data-provider rows. A `SauceDemoLoginPage` field set in `@BeforeMethod` was overwritten by another row's thread in this repo's first parallel run; it is now a method (`BaseTest.loginPage()`).
- *Singleton: where is it right here?* `ExtentManager` (one report per run) uses the holder idiom. Drivers should not be singletons.
- *Factory pattern?* `DriverFactory` hides how browsers are built (local vs Grid, options per browser).
- *Strategy pattern?* Different browser option builders behind one call are a simple form. A fuller version would be one `BrowserStrategy` class per browser.

---

## 6. Configuration, secrets and logging

- *Order of configuration sources?* `-D` system property, then environment variable, then the properties file (`config/Config`).
- *Where do secrets go?* Environment variables or a secret manager, injected by CI. Never in Git. The demo logins in this repo are public credentials printed on the demo pages.
- *Why a logger instead of `System.out`?* Levels, files, timestamps, thread names, and you can turn noise down per package.

---

## 7. Selenium Grid, Docker and CI

- *What is Selenium Grid 4 made of?* A hub (router, distributor, session map, event bus) and nodes that run browsers. `RemoteWebDriver` talks to the hub.
- *Why host networking in `docker-compose.yml`?* The local copies are served on 127.0.0.1 of the test machine. Containers on a bridge network can't reach that address.
- *What does the CI matrix buy you?* The same tests on Linux and Windows, Java 21 and 25, Chrome, Firefox and Edge, so a break shows up where it happens.
- *Why does the live job never block merges?* An outside site's outage is not a code defect. It is a signal to watch, not a gate.

---

## Real enterprise scenarios

1. *Tests pass locally and fail in CI.* Check headless window size, timing (CI is slower), missing fonts or locales, and leftovers from parallel runs. Use the report's screenshots and logs from the artifact.
2. *A demo or staging site goes down.* Separate tests that need the outside world (`live` group) from those that don't. Stub or self-host what you can, as the local copies here do (`-Dsite=local`): the same tests and locators, the page served from 127.0.0.1.
3. *The report is 300 MB.* Base64 screenshots on every step. Screenshot on failure only, or switch to file paths and compress artifacts.
4. *Flaky test.* Find the cause (usually a missing wait or shared data). Retry only as a temporary measure, and track retried tests. In this repo, one data-provider row failed on every parallel run and passed on retry; the retry hid a real thread-safety bug until the `retried` tag gave it away.

## Official documentation

- Selenium: https://www.selenium.dev/documentation/
- TestNG: https://testng.org/
- ExtentReports: https://www.extentreports.com/docs/versions/5/java/index.html
- AssertJ: https://assertj.github.io/doc/
- Selenium Grid in Docker: https://github.com/SeleniumHQ/docker-selenium
- Maven Surefire with TestNG: https://maven.apache.org/surefire/maven-surefire-plugin/examples/testng.html
