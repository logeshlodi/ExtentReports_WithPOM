# Contributing

This is a personal learning repo, but fixes and new examples are welcome.

1. Open an issue first for anything bigger than a typo, so we agree on the idea.
2. Branch from `main`, keep the change small and focused.
3. Run `./mvnw verify -Dheadless=true` and make sure it passes.
4. New browser examples run on a well-known public practice site by default (open it with `PracticeSiteServer.page("key.url", "local/copy.html")`, URL in `config.properties`), and also offline: add a local copy of the page under `src/test/resources/practice-site` with the same locators, and put the test in both groups, `{"local", "live"}`.
5. Explain *why* in comments and in the PR, because the repo is for learning.
6. Keep beginner examples simple; put enterprise patterns in the framework classes.

Code style: 4-space indentation, `final` where it helps, AssertJ for assertions, explicit waits only, no `Thread.sleep`, no secrets in code or config.
