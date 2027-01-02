# Glossary

Every word the chapters use that a beginner may not know, in plain English. Cricket comparisons
where they help.

| Word | What it means |
| --- | --- |
| **Artifact** | A file a CI run keeps after it ends, such as the Extent report, so you can download it. |
| **Assertion** | The line that checks a result, such as `assertThat(innings.score()).isEqualTo("CHE 196/3")`. If it is wrong, the test fails. |
| **Author (Extent)** | A tag that says who wrote a check. The report has a page per author. |
| **Base64** | A way to write a picture as plain text, so a screenshot can live inside the HTML report. |
| **Browser driver** | A small program (chromedriver, geckodriver, msedgedriver) that takes Selenium's commands and controls one browser. |
| **Build** | Turning the code into a program and running its tests. Here: `./mvnw test`. |
| **Category (Extent)** | A tag that groups entries, such as `smoke`, `batting` or `bowling`. The report can filter by it. |
| **CI (continuous integration)** | A server that builds and tests the code on every change. Here it is GitHub Actions. |
| **Component** | A page object for one part of a page used on many pages, such as a side menu. |
| **CSV file** | A plain text table: one row per line, values separated by commas, like `batting-card.csv`. |
| **Data-driven test** | One test method that runs once per row of data, like a bowling machine working through a list of deliveries. |
| **`@DataProvider`** | The TestNG method that hands rows of data to a data-driven test. |
| **Dependency** | A library the project uses, listed with its version in `pom.xml`. |
| **Device (Extent)** | A tag that says where a test ran or where its result is shown. The browser tests use the browser's name. |
| **Dry run** | A pass in which the JUnit Platform only looks for tests without running them. `TestListener` ignores it. |
| **Element** | One thing on a page: a button, a field, a heading, a table cell. |
| **Entry (Extent)** | One test in the report, an `ExtentTest`, with its steps and result. |
| **Explicit wait** | A wait for one condition, checked again and again until it is true or time runs out. |
| **ExtentReports** | The Java library that writes the HTML report. Also the name of its main class: the whole report. |
| **Flaky test** | A test that sometimes passes and sometimes fails with no change to the code. Usually a missing wait. |
| **`flush()`** | The call that writes the Extent report to its file. Nothing is written before it. |
| **Fluent page object** | A page object whose methods return a page, so calls chain into one sentence. |
| **Grid (Selenium Grid)** | Machines that run browsers for tests: a hub sends each request to a free node. |
| **Group (TestNG)** | A label on a test, such as `local` or `batting`, used to choose which tests run. |
| **Headless** | A browser running with no window on screen. Faster, and what CI uses. |
| **Implicit wait** | A setting that makes every `findElement` retry for a while. Set to zero here. |
| **JSON archive** | The results of a run saved as JSON, so several runs can be merged into one report. |
| **JUnit XML** | A standard results file, one per test class, in `target/surefire-reports`. Many tools can read it. |
| **Listener** | A class TestNG calls when a test starts, passes, fails or is skipped. `TestListener` writes the report. |
| **Locator** | How Selenium finds an element: by id, name, CSS selector, XPath or text. Like a named fielding position. |
| **Log** | A running diary of the test run, in the console and in `target/logs/test-automation.log`. |
| **Markup (Extent)** | Extra content in an entry: a table, a label, a code block or a list, made with `MarkupHelper`. |
| **Maven** | The build tool: downloads libraries and runs the tests. `./mvnw` is its wrapper. |
| **Node (Extent)** | A child entry inside an entry, for one step or one data row, such as one ball of an over. |
| **Page object** | A class for one page that holds its locators and actions, so tests never touch locators. |
| **PageFactory** | The Selenium helper that fills a page object's `@FindBy` fields. |
| **Parallel run** | Running several tests at once, each with its own browser, like several net lanes. |
| **Profile (Maven)** | A named set of settings in `pom.xml`, switched on with `-P`, such as `-Pparallel`. |
| **Reporter (Extent)** | The part that decides the report's file and look. `ExtentSparkReporter` writes HTML. |
| **Retry** | Running a failed test once more before it counts as failed. Like a review: use it rarely. |
| **Selenium Manager** | The part of Selenium that finds or downloads the right browser driver by itself. |
| **Selenium WebDriver** | The library that lets Java code control a browser. |
| **Skip** | A result for a test that could not run at all. Not the same as a failure. |
| **Smoke test** | A small set of the most important tests, run first to see if anything big is broken. |
| **Soft assertion** | An assertion that records a failure and carries on, so one test reports every wrong value. |
| **Spark** | Extent's HTML report, with pages for tests, tags, authors, devices and exceptions. |
| **Status** | The result of a logged line or an entry: INFO, PASS, WARNING, SKIP or FAIL. The worst one wins. |
| **Strike rate** | In cricket, runs scored per 100 balls faced, to one decimal place. The worked example tests it. |
| **Surefire** | The Maven plugin that runs the tests and writes results to `target/surefire-reports`. |
| **Test case** | One check written down: what to do, and what should happen. |
| **Test data** | The values a test uses, such as the batters in `batting-card.csv`. Never real passwords. |
| **TestNG** | The Java test framework here: it finds `@Test` methods, runs them and tells listeners what happened. |
| **`ThreadLocal`** | A Java box in which each thread sees only its own value. Keeps one browser per test in a parallel run. |
