# Chapter 1: setup (roadmap steps 1 and 2)

## About this chapter

- **Read time:** 20 minutes
- **Level:** Beginner
- **You need first:** [Chapter 0](00-start-from-zero.md) and the [worked example](worked-example-cricket.md)
- **By the end you can:** build the project, run all or part of it, and find every result it writes

## The big picture

```mermaid
flowchart LR
  W["./mvnw"] --> P[pom.xml<br/>versions and plugins]
  P --> D[Download the libraries<br/>Selenium, TestNG, Extent]
  D --> C[Compile src/test/java]
  C --> G{Which tests?<br/>groups and profiles}
  G --> R[Surefire runs them with TestNG]
  R --> T[target: reports, logs, results]
```

## Idea: the build

### What it is

"Building" means turning the Java files into a program and running its tests. One command does it
all: `./mvnw test`.

### Why we need it

Without a build tool you would download every library by hand, put it in the right place and type
long `java` commands. Everyone would do it slightly differently, and "it works on my laptop" would
be the answer to every problem.

### Cricket comparison

The ground staff before a match: roll the pitch, put up the stumps, mark the crease. Every match
starts on a pitch prepared the same way, so the result depends on the play, not on the pitch.

### In this repository

- `./mvnw -v` shows the Maven and Java versions. The wrapper in `.mvn/wrapper` downloads Maven 3.10.3.
- `./mvnw test -Dsite=local -Dheadless=true` runs every example on the local copies of the practice
  sites, with no browser windows.
- `./mvnw test -Dtest=ExtentReportsFeaturesTest` runs only the report examples, which need no browser.

### Common mistake

Running the build from the wrong folder. Every command runs from the repository root, the folder
that holds `pom.xml`.

## Idea: dependencies and versions

### What it is

A dependency is a library your code uses. `pom.xml` lists each one with its version, for example
`<extentreports.version>5.1.2</extentreports.version>`.

### Why we need it

Libraries change. Writing the exact version down means the build today and the build in six months
use the same code, on every computer.

### Cricket comparison

The team sheet handed to the match referee before the toss. It names exactly who plays. Nobody can
swap a player in halfway through without it being written down.

### In this repository

Read [`pom.xml`](../../pom.xml) top to bottom. All versions are in `<properties>`. Every dependency
has `<scope>test</scope>`, because everything here is test code under `src/test`. Dependabot
(`.github/dependabot.yml`) opens a pull request when a newer version comes out.

### Common mistake

Copying a library's version from an old blog post. Old versions of Selenium and Extent use methods
that no longer exist. Check the version in `pom.xml` first.

## Idea: TestNG groups

### What it is

A group is a label on a test: `@Test(groups = {"local", "batting"})`. You can then run only the tests
with a given label.

### Why we need it

A real project has hundreds of tests. Sometimes you want only the quick ones, only one area, or only
the ones that can run offline. Groups let you choose without changing code.

### Cricket comparison

A squad list with roles: openers, spinners, wicketkeepers. The selectors can ask for "all the
spinners" without reading every player's history.

### In this repository

- `local`: every example that can run with no internet (browser tests on local copies, and every
  report example). `pom.xml` runs this group by default (`<groups>local</groups>`).
- `live`: only the browser tests, on the public practice sites.
- The cricket tests add `smoke`, `batting` or `bowling`, and the [report](worked-example-cricket.md#step-6-categories-authors-and-devices)
  uses the same words as categories.
- `learning-failures`: one example that fails on purpose, left out of the normal run.

Try `./mvnw test -Dgroups=bowling`: only the bowling checks run.

### Common mistake

Forgetting the `local` group on a new test. Surefire only runs the `local` group by default, so a
test with only `groups = "smoke"` never runs in the normal build, and nobody notices.

## Idea: profiles

### What it is

A profile is a named set of settings in `pom.xml` that you switch on with `-P`, for example
`./mvnw test -Pparallel`.

### Why we need it

Some runs need several settings changed at once. A profile gives that set one short name.

### Cricket comparison

Match formats. "T20" changes the overs, the powerplay and the fielding rules in one word. You do not
list every rule before each match.

### In this repository

`pom.xml` has two profiles:

- `live` runs the `live` group: every browser test on its public site.
- `parallel` runs test methods three at a time (see [Chapter 4](04-scale-and-delivery.md)).

### Common mistake

Typing `-Dparallel` instead of `-Pparallel`. `-D` sets one value; `-P` switches on a profile. Maven
does not warn you about a `-D` value nobody reads.

## Idea: the target folder

### What it is

`target/` is where the build puts everything it makes: compiled classes, test results, reports and
logs. It is deleted and made again whenever you want.

### Why we need it

Keeping build output in one folder keeps the source clean, and `.gitignore` makes sure no report is
committed by mistake.

### Cricket comparison

The scoreboard at the end of the day. It shows this match's numbers. Tomorrow it is wiped for a new
match, and nobody carves today's score into the pitch.

### In this repository

| What | Where |
| --- | --- |
| The Extent report of a normal run | `target/extent-reports/extent-report.html` |
| One small report per Extent feature, and the cricket report | `target/extent-reports/examples/` |
| TestNG results, one file per class | `target/surefire-reports/` |
| The log file | `target/logs/test-automation.log` |

### Common mistake

Reading yesterday's report. Run `./mvnw clean test` when you are not sure that the report is from
your latest run.

## Try it yourself

1. Run `./mvnw test -Dtest=ExtentReportsFeaturesTest` and open three files in
   `target/extent-reports/examples/`.
2. Run `./mvnw test -Dtest='io.github.logeshlodi.extentreports.reports.cricket.**' -Dgroups=batting`.
   Which cricket tests ran, and which did not?
3. In `config.properties`, change `retry.max` to `0`, run again, and put it back.

## Quiz

1. Where are the library versions written?
   <details><summary>Answer</summary>In the <code>&lt;properties&gt;</code> section at the top of <code>pom.xml</code>.</details>
2. What is the difference between `-D` and `-P`?
   <details><summary>Answer</summary><code>-D</code> sets one value, such as <code>-Dsite=local</code>. <code>-P</code> switches on a profile, a named set of settings in <code>pom.xml</code>.</details>
3. Why does a normal `./mvnw test` not run `AfterMethodReportingTest.failTest`?
   <details><summary>Answer</summary>It is only in the <code>learning-failures</code> group, and the build runs the <code>local</code> group by default.</details>
4. Should `target/` be committed to Git?
   <details><summary>Answer</summary>No. It is build output: it is made again on every run and is listed in <code>.gitignore</code>.</details>

## Summary

- `./mvnw test` builds and tests; run it from the folder with `pom.xml`.
- Versions live in `pom.xml`'s `<properties>`.
- Groups choose tests by label; the default group is `local`.
- Profiles switch on several settings at once with `-P`.
- Everything the build makes goes into `target/`.

## Next

[Chapter 2: Selenium and page objects](02-selenium-and-page-objects.md). Interview questions on
TestNG are in [interview-prep.md](../interview-prep.md#3-testng).
