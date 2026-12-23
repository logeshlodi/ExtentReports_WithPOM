# Contributing

This is a personal learning repo, but fixes and new examples are welcome.

1. Open an issue first for anything bigger than a typo, so we agree on the idea.
2. Branch from `master`, keep the change small and focused.
3. Run `cd ExtentReports_WithPOM && ./mvnw verify -Dheadless=true` and make sure it passes.
4. New examples should run offline: add a page under `src/test/resources/practice-site` rather than depend on a public site. Put anything that needs the internet in the `live` group.
5. Explain *why* in comments and in the PR, because the repo is for learning.
6. Keep beginner examples simple; put enterprise patterns in the framework classes.

Code style: 4-space indentation, `final` where it helps, AssertJ for assertions, explicit waits only, no `Thread.sleep`, no secrets in code or config.
