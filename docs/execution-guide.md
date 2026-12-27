# Execution guide

Commands run from the repository root. On Windows use `mvnw.cmd`, or `.\mvnw.cmd` in PowerShell.

## 1. Set up

1. Install a JDK 21 or newer and check `java -version`.
2. Install Chrome (or Firefox or Edge).
3. Clone the repo and run `./mvnw -B test -Dheadless=true`. The first run downloads Maven, the libraries and the browser driver.

## 2. Build and run

| Goal | Command |
|------|---------|
| Compile only | `./mvnw test-compile` |
| Every example, browser examples on the live sites (default) | `./mvnw test` |
| The same on the local copies (offline) | `./mvnw test -Dsite=local` (or `SITE=local`) |
| Build, test and run plugin checks | `./mvnw verify` |
| Headless | `./mvnw test -Dheadless=true` |
| Firefox / Edge / Safari | `./mvnw test -Dbrowser=firefox` |
| One class or method | `./mvnw test -Dtest=UpdateProfileTest` or `-Dtest=SauceDemoLoginTest#invalidLoginWithEmptyUsername` |
| Parallel | `./mvnw test -Pparallel` |
| Only the browser examples, on the live sites | `./mvnw test -Plive` |
| A suite file | `./mvnw test-compile exec:exec -Dsuite=suites/page-factory.xml` (local copies: `SITE=local ./mvnw ...`, since exec:exec starts its own JVM) |
| No retries | `./mvnw test -Dretry.max=0` |
| Longer waits | `./mvnw test -Dtimeout.seconds=20` |

Environment variables work too: `BROWSER=firefox HEADLESS=true ./mvnw test`.

## 3. Reports

- `target/extent-reports/extent-report.html`: the run's Extent report
- `target/extent-reports/examples/`: one report per ExtentReports feature example
- `target/logs/test-automation.log`: Log4j file log
- `target/surefire-reports/`: JUnit XML for CI tools
- `target/testng-output/`: TestNG's own reports when you use `exec:exec`

## 4. IntelliJ IDEA

1. File > Open, pick `pom.xml`, open as project.
2. Project SDK: 21 or newer.
3. The TestNG plugin is bundled. Right-click a test class or a `suites/*.xml` file > Run.
4. To pass settings, edit the run configuration's VM options, e.g. `-Dbrowser=firefox -Dheadless=true`.

## 5. Eclipse

1. File > Import > Maven > Existing Maven Projects, pick `ExtentReports_WithPOM`.
2. Install "TestNG for Eclipse" from the Marketplace.
3. Right-click a class or suite > Run As > TestNG Test.

Eclipse's `.classpath`, `.project` and `.settings` files are made by the import and are not committed. The old ones pointed at jar files on one D: drive.

## 6. VS Code

1. Install the "Extension Pack for Java" (the repo recommends it in `.vscode/extensions.json`).
2. Open the `ExtentReports_WithPOM` folder. The Testing panel lists the TestNG tests.

## 7. CI (GitHub Actions)

`.github/workflows/ci.yml` runs on every push to main, every pull request, by hand and every Monday:

| Job | What it proves |
|-----|----------------|
| `test` matrix | On the local copies (`SITE=local`): builds on Linux and Windows, Java 21 and 25, Chrome, Firefox and Edge; the Linux Chrome job also runs the suite files with `exec:exec` |
| `parallel` | On the local copies: everything passes three at a time (Surefire profile and `suites/parallel.xml`) |
| `grid` | On the local copies: everything passes on a Selenium Grid in Docker, Chrome and Firefox |
| `live` | Every browser example on its live site (OrangeHRM demo, Sauce Demo, the-internet), with `-Plive` and with `suites/all.xml`; prints the test totals in the run summary; allowed to fail, because the sites are outside our control |

Each job uploads its Extent report as an artifact: open the run, scroll to Artifacts and download it.

## 8. Docker and Selenium Grid

```bash
docker compose up -d                                   # hub + Chrome + Firefox nodes
curl -s http://localhost:4444/status                   # wait for "ready": true
./mvnw test -Dgrid.url=http://localhost:4444 -Dbrowser=chrome
./mvnw test -Dgrid.url=http://localhost:4444 -Dbrowser=firefox -Pparallel
docker compose down
```

Watch a session live: open http://localhost:4444/ui, pick the running session and use the camera icon (VNC, password `secret`).

The compose file uses host networking so the browsers in the containers can open `127.0.0.1`, where the tests serve the local copies of the practice pages (the Grid job uses `SITE=local`). That needs Linux, or Docker Desktop 4.34+ with host networking turned on. Without it, run the Grid tests from Linux or CI.

## 9. Troubleshooting

| Symptom | Cause and fix |
|---------|---------------|
| `Could not start a new session` | Browser missing or too old. Update it, or pick another with `-Dbrowser=`. |
| Driver download fails behind a proxy | Selenium Manager respects `HTTPS_PROXY`; or put the driver on `PATH`. |
| `NoSuchMethodError ... junit.platform` | Don't add `junit-platform-launcher` yourself; Surefire brings a matching one. |
| `suiteXmlFiles is not supported` | Surefire 3.6+; run suites with `exec:exec -Dsuite=...`. |
| Element not clickable in headless mode | The window is small. `DriverFactory` sets 1920x1080 for headless; keep it. |
| Report is empty | `flush()` never ran. Make sure `TestListener` is on the class (it is, through `BaseTest`). |
| Tests pass alone but fail in parallel | Shared state. Look for static fields and per-test values kept in fields. |
