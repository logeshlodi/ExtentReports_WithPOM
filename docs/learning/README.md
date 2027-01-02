# Learning order

New here? Read [Start here](start-here.md) first: it tells you which steps to take and which to skip.

Every step has four parts, the same in each of these learning repositories:

- **Read:** the chapter or the test to read.
- **Run:** the command that shows it working. On Windows use `mvnw.cmd` instead of `./mvnw`.
- **Try:** a small change to make, then watch what happens.
- **Check:** questions to answer from memory, in the chapter's quiz and in [interview-prep.md](../interview-prep.md).

Words you do not know are in the [glossary](glossary.md). Commands you type often are in the
[cheat sheet](../cheat-sheet.md). How the parts fit together is in [architecture](../architecture.md).
The full list of the 21 roadmap steps, with every class, is in the [learning roadmap](../learning-roadmap.md).

```mermaid
flowchart LR
  S0[0. Start from zero] --> WE[Worked example:<br/>cricket test run]
  WE --> S1[1. Setup<br/>roadmap steps 1-2]
  S1 --> S2[2. Selenium and page objects<br/>steps 3-10]
  S2 --> S3[3. Reporting and the framework<br/>steps 11-16]
  S3 --> S4[4. Scale and delivery<br/>steps 17-21]
  S4 --> I[Interview prep]
```

Browser tests run on public practice sites by default. Add `-Dsite=local` to use the local copies
with no internet, and `-Dheadless=false` to watch the browser.

| Step | Read | Run | Try | Check |
| --- | --- | --- | --- | --- |
| 0 | [Start from zero](00-start-from-zero.md) | `./mvnw test -Dtest=ExtentReportsFeaturesTest` | Open `01-basics.html` and find the test's name | [Quiz](00-start-from-zero.md#quiz) |
| WE | [Worked example: a cricket test run](worked-example-cricket.md) | `./mvnw test -Dtest='io.github.logeshlodi.extentreports.reports.cricket.**'` | The three "break it on purpose" changes | Explain each step to a friend |
| 1 | [Setup](01-setup.md): the build, versions, groups, profiles, `target` | `./mvnw test -Dgroups=bowling` | Set `retry.max` to `0` and run again | [Quiz](01-setup.md#quiz), [interview: TestNG](../interview-prep.md#3-testng) |
| 2 | [Selenium and page objects](02-selenium-and-page-objects.md): PageFactory, waits, components, fluent pages, assertions, data | `./mvnw test -Dtest='OrangeHrmLoginTest,UpdateProfileTest,AdvancedPageFactoryTest,SauceDemoLoginTest' -Dsite=local` | Add a batter to `batting-card.csv` | [Quiz](02-selenium-and-page-objects.md#quiz), [interview: POM](../interview-prep.md#1-page-object-model-and-pagefactory) |
| 3 | [Reporting and the framework](03-reporting-and-the-framework.md): entries, statuses, tags, screenshots, listener, retry, threads, logs | `./mvnw test -Dtest='ExtentReportsFeaturesTest,AfterMethodReportingTest'` | Add a category to a cricket entry | [Quiz](03-reporting-and-the-framework.md#quiz), [interview: Extent](../interview-prep.md#4-extentreports) |
| 4 | [Scale and delivery](04-scale-and-delivery.md): parallel, Grid, CI, run history, merged reports | `./mvnw test -Dtest=RunHistoryTest` | Add a `run-4.xml` | [Quiz](04-scale-and-delivery.md#quiz), [interview: framework](../interview-prep.md#5-framework-design-and-parallel-runs) |
| Next | [Enterprise notes](../enterprise-notes.md), [report tools](../report-tools.md) | `./mvnw test -Dsite=local -Dheadless=true` | Add your own cricket check to `CricketTestRun` | [Interview prep](../interview-prep.md) |

At about an hour a day, steps 0 to 2 take a week, and the rest another week.

## How to use a step

1. Read the chapter once, quickly. Then open the test it names and read it slowly: the Javadoc
   explains why, not just what.
2. Run the command, open the report in `target/extent-reports/`, and find your test in it.
3. Make the "Try" change and predict what will happen before you run it.
4. Answer the quiz out loud before you open the answers.
5. Break something on purpose and fix it. A test you have broken is a test you understand.

Each chapter follows the same [chapter template](chapter-template.md).
