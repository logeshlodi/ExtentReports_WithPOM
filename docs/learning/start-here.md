# Start here

This repository has 21 roadmap steps, 13 ExtentReports feature examples and 33 tests for common web
controls. Nobody needs all of it on day one. Find the line that sounds like you, and follow it.

| You are | Start with | Then | Skip for now |
| --- | --- | --- | --- |
| A school or college student | [Start from zero](00-start-from-zero.md) | The [worked example](worked-example-cricket.md), then step 1 | Grid, parallel runs, run history, the controls tests |
| A fresher in your first testing job | The [worked example](worked-example-cricket.md) | Steps 1 to 3 | Grid and run history until step 3 works |
| A manual tester moving to automation | [Start from zero](00-start-from-zero.md), the part on manual and automated testing | The worked example's "test it by hand first", then steps 1 to 3 | Parallel runs and Grid until step 3 works |
| An automation engineer | The [architecture](../architecture.md) and the [cheat sheet](../cheat-sheet.md) | Steps 3 and 4, then [interview prep](../interview-prep.md) | Steps 0 and 1 |
| Preparing for an interview | [Interview prep](../interview-prep.md) | Each chapter's quiz and "common mistake" | Nothing: read the mistakes in every chapter |

## What you need

- Java 21 or newer. See [Prerequisites](../../README.md#prerequisites).
- For the browser tests: Chrome, Firefox or Edge. The worked example and the report examples need no browser.
- Nothing else: `./mvnw` downloads Maven and the libraries, and Selenium Manager finds the browser driver.
- No internet needed for the tests themselves with `-Dsite=local`: every practice page has a local
  copy in `src/test/resources/practice-site`.

## Your first ten minutes

```bash
git clone https://github.com/logeshlodi/learn-extent-reports.git
cd learn-extent-reports
./mvnw test -Dtest='io.github.logeshlodi.extentreports.reports.cricket.**'   # no browser, a minute the first time
# now open target/extent-reports/examples/00-cricket-test-run.html in your browser
./mvnw test -Dtest=SauceDemoLoginTest -Dsite=local -Dheadless=false         # watch a browser test
# then open target/extent-reports/extent-report.html
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

Then go to the [learning order](README.md).

## Keep these open beside you

- The [glossary](glossary.md), for any word you do not know.
- The [cheat sheet](../cheat-sheet.md), for commands and code you type often.
