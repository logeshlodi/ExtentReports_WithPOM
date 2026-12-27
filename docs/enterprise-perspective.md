# Enterprise perspective

For each main building block: why teams use it, when not to, and what it costs.

| Module | Why enterprises use it | When not to | Advantages | Disadvantages | Scale, maintenance, performance, security |
|--------|------------------------|-------------|------------|---------------|--------------------------------------------|
| **Page Object Model** (`pageObjects`, `pages`) | UI changes touch one class; tests read as user intent | Tiny one-off scripts | Reuse, readability, one place per locator | More classes; badly designed objects become dumping grounds | Scales well if pages stay small; pair with components |
| **PageFactory** | Short, declarative locators | Pages that re-render a lot, or teams that want explicit `By` + waits | Less code | Hidden lookups, stale elements with `@CacheLookup` | Lookups happen on every use; fine at test scale |
| **Page components** (`pageComponents`) | Shared widgets (menus, grids, dialogs) across many pages | Pages with no repeated UI | Removes duplicate locators, scoped lookups | One more layer to learn | Big win in large apps with a design system |
| **Fluent pages** (`pages/LoginPage`) | Tests that read as sentences | Flows with many branches | Discoverable API in the IDE | Wrong return types after navigation | Keep chains short so failures are easy to place |
| **ExtentReports** (`extentreports`, `TestListener`) | A readable HTML report for people outside QA | Teams already on Allure or a test-management tool | One self-contained file; full control from code | You write and maintain the listener; no history or trends | Base64 screenshots grow files; screenshot on failure only. Reports can show data, so don't log secrets |
| **Retry** (`Retry`, `AnnotationTransformer`) | Keeps pipelines green against rare infrastructure blips | As a fix for flaky tests | Fewer false alarms | Hides real flakiness and slows failing runs | Cap at 1; report retried tests and fix them |
| **Config** (`config/Config`) | One build runs on laptops, CI and Grids | Never really; even small suites benefit | No code edits per environment | Typos fall back to defaults silently | Secrets come from the environment; nothing secret in Git |
| **DriverFactory + ThreadLocal** (`driver`) | Safe parallel runs, one switch for local or remote | Never for parallel; a static driver is fine for a single script | Isolation, cross-browser | Must always quit, or browsers leak | Per-method browsers cost seconds each; parallelism pays it back |
| **Live sites with local copies** (`practice`) | Real public pages by default, plus local copies with the same locators for deterministic offline CI | When the real app is what you must test | Fast, offline, stable in CI | Pages can drift from the real thing | Binds to 127.0.0.1 only; nothing is exposed |
| **Parallel execution** (`-Pparallel`) | Shorter feedback loops | Tests that share accounts or data | Large speed-ups | Exposes hidden shared state | Size threads to CPU and Grid slots |
| **Selenium Grid** (`docker-compose.yml`) | Many browsers and versions, many sessions | Small suites on one machine | Scale out, browser variety | Infrastructure to run and update | Pin image versions; Grid nodes can reach your network, so keep them private |
| **CI matrix** (`ci.yml`) | Catch OS, JDK and browser breaks early | Never; trim the matrix if it's too slow | Confidence across platforms | More CI minutes | `contents: read` permissions; Dependabot keeps actions and libraries current |

## Security notes

- The only credentials in the repo are the demo logins that the OrangeHRM demo and Sauce Demo print on their own login pages.
- Real credentials belong in CI secrets or a vault, read through `Config` from environment variables.
- Reports, screenshots and logs can capture personal or secret data. They are build output (`target/`) and ignored by Git.
- Dependabot watches Maven and GitHub Actions updates; CI runs with read-only repository permissions.
