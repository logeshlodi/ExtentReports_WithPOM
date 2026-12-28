# Test report tools: what each one is for

This repository builds HTML reports with ExtentReports. The bookmarked reporting projects solve the same
problem in other ways; this page says what each does and when to pick it. Lesson 19
(`reports/history/RunHistoryTest`) borrows their most useful idea, a history across runs, and builds it in
Java from JUnit XML files.

| Tool | Language and runner | Input | What it adds | Pick it when |
|---|---|---|---|---|
| ExtentReports 5 (this repo) | Java, any runner | Calls from your code or a listener | One HTML file, nodes, tags, screenshots, JSON archive to merge runs | You want full control from Java and one file to share |
| Allure | Many languages, through adapters | Result files written by the adapter | Steps, attachments, history and trends, many integrations | A team wants one report format across stacks and history in CI |
| Ortoni Report (ortoniKC) | Playwright (TypeScript) | Playwright's reporter API | Dashboard, analytics, flaky and slow tests, retries side by side, test history | You run Playwright and want a richer report than the built-in HTML one |
| Multiple Cucumber HTML Reporter (WasiqB, forked by ortoniKC) | Node.js | Cucumber JSON files | Feature overview across many runs and browsers in one report | You have Cucumber JSON from several browsers or devices to combine |
| Reporter Engine (Qeagle) | React and Node.js service | Results sent to its API during the run | Live dashboard, projects, trends over time, artifacts in a database | You want a hosted, live reporting service rather than a file |

## Ideas worth taking from them

- **Keep a history.** One run tells you what broke; ten runs tell you what is flaky and what is getting slower.
  Lesson 19 reads three runs and finds the flaky test, the new failure and the slowest tests.
- **Separate flaky from new failures.** A test that flips between pass and fail needs fixing in the test or the
  environment; a test that always passed and now fails points at a change in the product. Look at that one first.
- **Use a format every tool understands.** JUnit XML is written by Surefire, Gradle, TestNG, Playwright, Cypress
  and pytest, and read by every CI server, so a history built on it outlives any one framework.
- **Report after the run, from files.** Building the report from result files keeps the tests free of reporting
  code and lets you rebuild a report without running anything again.

Licences: Ortoni Report is GPL-3.0; Multiple Cucumber HTML Reporter and Reporter Engine are MIT. Nothing from
them is copied here; lesson 19 is new code.
