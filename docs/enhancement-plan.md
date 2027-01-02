# Enhancement plan

Where this repository stands, and what to improve next, in order. The same page is in each of
these learning repositories. Tick items off in the pull request that does them.

## Where it stands (January 2027)

| Area | State |
| --- | --- |
| Topics | 21 roadmap steps: PageFactory and fluent page objects, 13 ExtentReports features, listener, retry, parallel runs, Grid, run history |
| Browser tests | On live practice sites by default and on local copies with `-Dsite=local`; 33 tests for common web controls |
| Report examples | 13 feature examples, the `@AfterMethod` style, run history, and the cricket worked example, all without a browser |
| Beginner docs | [Start here](learning/start-here.md), [learning order](learning/README.md), four chapters, a [cricket worked example](learning/worked-example-cricket.md), [glossary](learning/glossary.md), [cheat sheet](cheat-sheet.md) |
| Architecture | [Three diagrams](architecture.md): the parts, one test run, CI |
| Interview prep | [interview-prep.md](interview-prep.md), plus a quiz in every chapter |
| CI | OS, Java and browser matrix, parallel, Grid and live-sites jobs, docs check, security scan, test summary |

## Done in the beginner-kit pull request

- [x] Beginner chapters that follow one [template](learning/chapter-template.md), with a cricket comparison for every idea
- [x] A worked example: a cricket test run whose Extent report shows passes, a failure with its reason and steps, a skip, categories, authors and devices (`reports/cricket`, 13 test methods)
- [x] Start here, learning order with Read, Run, Try and Check, glossary and cheat sheet
- [x] Architecture page with Mermaid diagrams
- [x] Docs check workflow: Markdown, links and diagrams
- [x] Security workflow: CodeQL for Java and the workflows, a secret scan of new commits, a review of new dependencies
- [x] A test summary on every CI run's page, from one shared script

## Next, in order

1. **Publish the latest Extent report to GitHub Pages.** A link in the README to the last green run's
   report lets anyone see what Extent looks like without cloning the repository.
2. **Merge the CI jobs' reports into one.** Each job saves a JSON archive with `JsonFormatter`, and a
   last job merges them with `createDomainFromJsonArchive`, as feature example 12 does by hand.
3. **Feed the run history from real CI runs.** Keep the JUnit XML of the last ten runs as an artifact
   and run `RunHistory` on them, so the flaky-test list is about this repository, not made-up runs.
4. **A cricket browser example.** A local scoreboard page in `practice-site` with a page object and
   browser tests, so `TestListener` writes the cricket entries and adds a screenshot to a failure.
5. **Allure next to Extent**, as the README's future enhancements suggest, with the same cricket run
   in both, so [report-tools.md](report-tools.md) can show the two reports side by side.
6. **A chapter on debugging a failed CI run:** reading the summary, downloading the Extent report
   artifact, finding the screenshot and re-running one test locally.

## Not planned

- Moving every browser example to local copies only: the live sites are the default on purpose, so a
  learner sees real pages.
- Removing PageFactory: it is one of the topics this repository teaches, beside fluent page objects.
