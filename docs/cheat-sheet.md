# ExtentReports cheat sheet

One page of the commands and code this repository uses: ExtentReports 5, TestNG and Selenium. On
Windows use `mvnw.cmd` instead of `./mvnw`. New words are in the [glossary](learning/glossary.md).

## Commands

```bash
./mvnw test                                        # every example (browser tests on the live sites)
./mvnw test -Dsite=local -Dheadless=true           # the same, offline on local copies, no windows
./mvnw test -Dtest=ExtentReportsFeaturesTest       # the 13 Extent features, no browser
./mvnw test -Dtest='io.github.logeshlodi.extentreports.reports.cricket.**'   # the cricket worked example
./mvnw test -Dtest=SauceDemoLoginTest#invalidLoginWithEmptyUsername          # one method
./mvnw test -Dgroups=bowling                       # one TestNG group
./mvnw test -Dtest=AfterMethodReportingTest -Dgroups=learning-failures       # the failure on purpose
./mvnw test -Dbrowser=firefox                      # or edge, safari
./mvnw test -Pparallel                             # three test methods at a time
./mvnw test -Plive                                 # only the browser tests, on the live sites
./mvnw test-compile exec:exec -Dsuite=suites/all.xml    # a TestNG suite file, the classic way
./mvnw test -Dretry.max=0                          # no retries
./mvnw test -Dextent.report.path=target/extent-reports/mine.html   # report somewhere else
docker compose up -d && ./mvnw test -Dgrid.url=http://localhost:4444   # on a Selenium Grid
```

## Make a report

```java
ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/report.html");
spark.config().setDocumentTitle("Cricket test run");
spark.config().setReportName("Chennai Chargers v Mumbai Mavericks");
spark.config().setTheme(Theme.STANDARD);            // or Theme.DARK
ExtentReports extent = new ExtentReports();
extent.attachReporter(spark);
extent.setSystemInfo("Match", "Chennai Chargers v Mumbai Mavericks");
// ... create and log entries ...
extent.flush();                                     // writes the file: always call it
```

## Entries, steps and results

```java
ExtentTest test = extent.createTest("Over 33", "4, 1, 0, 6, 2, 1 is 14 runs");
test.info("Bowl the whole over");                   // a step, does not change the result
test.pass("CHE 196/3");  test.warning("Slow over rate");
test.skip("No ball-tracking feed");  test.fail("Expected 83.8 but was 84.0");
test.fail(new IllegalStateException("Score missing"));   // with its stack trace
ExtentTest ball = test.createNode("Ball 32.1: 4 to Rohan Iyer");   // a child step
ball.pass("CHE 186/3");
// The worst status wins: FAIL > SKIP > WARNING > PASS > INFO
```

## Tags, markup and screenshots

```java
test.assignCategory("bowling").assignAuthor("Logesh").assignDevice("chrome");   // no spaces in names
test.info(MarkupHelper.createLabel("CHE 196/3", ExtentColor.GREEN));
test.info(MarkupHelper.createTable(new String[][] {{"Field", "Expected", "Actual"}, {"SR", "83.8", "84.0"}}));
test.info(MarkupHelper.createCodeBlock("{\"runs\": 14}", CodeLanguage.JSON));
String png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
test.fail("Score wrong", MediaEntityBuilder.createScreenCaptureFromBase64String(png).build());
```

## Read a report back in a test

```java
extent.getStats().getParent();                      // Map<Status, Long>: how many passed, failed, skipped
extent.getReport().getTestList();                   // every entry, with getName(), getStatus(), getLogs()
extent.keepLastRetryOnly(true);                     // a retried test shows once, with its last result
extent.createDomainFromJsonArchive(jsonFile);       // merge a saved JSON run into this report
```

## TestNG

```java
@Test(groups = {"local", "batting"}, description = "0a. Strike rate is runs x 100 / balls")
@Test(dataProvider = "battingCard")                 // one run per row
@DataProvider(name = "battingCard") public Object[][] battingCard() { ... }
@Test(expectedExceptions = IllegalArgumentException.class)
@BeforeClass(alwaysRun = true)  @BeforeMethod(alwaysRun = true)  @AfterMethod(alwaysRun = true)
@Listeners(TestListener.class)                      // on BaseTest: reporting for every browser test
throw new SkipException("Needs the live site");     // a skip with a reason
```

## AssertJ

```java
assertThat(innings.score()).isEqualTo("CHE 196/3");
assertThat(StrikeRate.of(64, 58)).hasToString("110.3");
SoftAssertions softly = new SoftAssertions();
softly.assertThat(innings.overs()).isEqualTo("33.0");
softly.assertAll();                                 // never forget this line
```

## Selenium in this repository

```java
WebDriver driver = DriverFactory.start();           // this thread's browser, from Config
driver.get(PracticeSiteServer.page("sauce.url", "saucedemo/index.html"));   // live URL or local copy
new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.elementToBeClickable(locator));
@FindBy(name = "password") private WebElement password;   // PageFactory field
PageFactory.initElements(driver, this);
DriverFactory.quit();                               // quits and clears the ThreadLocal
```

## Where things are

| Looking for | Path |
| --- | --- |
| The run's Extent report | `target/extent-reports/extent-report.html` |
| Feature examples and the cricket report | `target/extent-reports/examples/` |
| TestNG results (JUnit XML) | `target/surefire-reports/` |
| Log file | `target/logs/test-automation.log` |
| Settings | `src/test/resources/config.properties` |
| Cricket test data | `src/test/resources/cricket/` |
| Local copies of the practice sites | `src/test/resources/practice-site/` |
| Suite files | `suites/` |
