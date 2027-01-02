# Chapter 2: Selenium and page objects (roadmap steps 3 to 10)

## About this chapter

- **Read time:** 30 minutes
- **Level:** Beginner to intermediate
- **You need first:** [Chapter 1](01-setup.md), and Chrome, Firefox or Edge on your computer
- **By the end you can:** write a page object, wait for a slow page, and check many values in one test

Every browser test here runs on a public practice site by default. Add `-Dsite=local` to use the
local copies in `src/test/resources/practice-site` instead, with no internet. Add
`-Dheadless=false` to watch the browser.

## The big picture

```mermaid
flowchart LR
  T[Test<br/>intent and assertions] --> P[Page object<br/>locators and actions]
  P --> C[Component<br/>part of a page]
  P --> W[Explicit wait]
  W --> B[Browser]
  D[DataProvider rows] --> T
  T --> A{Hard or soft<br/>assertions}
```

## Idea: PageFactory and @FindBy (steps 3, 4 and 6)

### What it is

A page object is a class for one page. PageFactory fills its `WebElement` fields for you, using the
locator written above each field with `@FindBy`.

### Why we need it

If every test wrote its own locators, a change to one button would mean editing every test. With a
page object, the locator is written once.

### Cricket comparison

The fielding plan the captain writes before the match: "third man", "deep square leg". Fielders
look at the plan, not at each other. A `@FindBy` is one line of that plan.

### In this repository

- [`LoginWithoutFindByTest`](../../src/test/java/io/github/logeshlodi/extentreports/pagefactory/LoginWithoutFindByTest.java):
  no annotations at all. The fields `username` and `password` are found by their name.
- [`OrangeHrmLoginPage`](../../src/test/java/io/github/logeshlodi/extentreports/pages/OrangeHrmLoginPage.java):
  `@FindBy(how = How.NAME, using = "username")` and the short form `@FindBy(name = "password")`.
- [`AdvancedFindByPage`](../../src/test/java/io/github/logeshlodi/extentreports/pages/AdvancedFindByPage.java):
  `@FindBys` (all locators, chained), `@FindAll` (any locator), `@CacheLookup` and
  `AjaxElementLocatorFactory`.

Run: `./mvnw test -Dtest=OrangeHrmLoginTest -Dsite=local -Dheadless=false`

### Common mistake

Making the fields `static`. Every test then shares one element, and two tests in parallel click
each other's buttons. Keep page object fields as instance fields.

## Idea: explicit waits (step 5)

### What it is

A wait pauses the test until something is true: the element is visible, the button is clickable,
the loader has gone.

### Why we need it

Pages load in the background. A test that reads too early reads the old page and fails, even though
nothing is broken. That is the most common cause of a **flaky test**.

### Cricket comparison

A fielder under a high catch watches the ball and closes their hands when it arrives.
`Thread.sleep` is closing your hands after two seconds, whatever the ball does. An explicit wait
watches the ball.

### In this repository

[`UpdateProfileTest`](../../src/test/java/io/github/logeshlodi/extentreports/tests/UpdateProfileTest.java)
waits with `wait.until(ExpectedConditions.elementToBeClickable(...))` and for the loader to disappear
with `invisibilityOfElementLocated`. `DriverFactory` sets the implicit wait to zero, so only explicit
waits ever wait.

### Common mistake

Fixing a flaky test with `Thread.sleep(3000)`. It makes every run slower and still fails on a slow
day. No test or page object in this repository calls `Thread.sleep`.

## Idea: components (step 7)

### What it is

A component is a page object for one part of a page that appears on many pages, such as a side menu.
It finds everything from its own root element.

### Why we need it

The same menu is on every page. Writing its locators in every page object repeats them many times.
Because a component searches only inside its root, its locators cannot match something elsewhere on
the page by accident.

### Cricket comparison

The slip cordon. First slip, second slip and gully move together as one unit, and the captain places
the whole unit, not each fielder one by one.

### In this repository

[`MainMenuComponent`](../../src/test/java/io/github/logeshlodi/extentreports/components/MainMenuComponent.java)
finds `ul.oxd-main-menu` once, then `itemNames()` and `open("My Info")` search only inside it.
[`AdvancedPageFactoryTest.mainMenuComponent`](../../src/test/java/io/github/logeshlodi/extentreports/tests/AdvancedPageFactoryTest.java)
uses it.

### Common mistake

Searching from the driver inside a component (`driver.findElement(...)`). That searches the whole
page again and loses the reason for having a component.

## Idea: fluent page objects (step 8)

### What it is

A fluent page object returns a page from every method, so calls can be chained:
`loginPage().open().login(user, password).logout().verifyOnLoginPage()`.

### Why we need it

The test reads like one sentence of what a user does. The waiting and clicking live in a base class,
so every page object gets them for free.

### Cricket comparison

A ball-by-ball commentary: "Pillai runs in, bowls, Iyer drives, four runs". Each action leads into
the next, and you can follow the whole over in one breath.

### In this repository

[`BasePage`](../../src/test/java/io/github/logeshlodi/extentreports/pages/BasePage.java) has
`click`, `writeText` and `readText`, each with a wait inside.
[`SauceDemoLoginPage`](../../src/test/java/io/github/logeshlodi/extentreports/pages/SauceDemoLoginPage.java)
extends it, and [`SauceDemoLoginTest`](../../src/test/java/io/github/logeshlodi/extentreports/tests/SauceDemoLoginTest.java)
chains its methods.

Run: `./mvnw test -Dtest=SauceDemoLoginTest -Dsite=local`

### Common mistake

Putting assertions deep inside page objects for everything. A `verify...` method is fine for a
common check, but the test should still say what it expects.

## Idea: hard and soft assertions (step 9)

### What it is

A hard assertion (`assertThat(...)`) stops the test at the first wrong value. A soft assertion
(`SoftAssertions`) writes each wrong value down, carries on, and reports them all at the end with
`assertAll()`.

### Why we need it

When a page shows ten values, you want to know all the wrong ones in one run, not fix them one at a
time over ten runs.

### Cricket comparison

A hard assertion is the umpire stopping play at the first no-ball. A soft assertion is the match
referee's notebook: every problem is written down, and the whole list is read out after the match.

### In this repository

[`AdvancedPageFactoryTest`](../../src/test/java/io/github/logeshlodi/extentreports/tests/AdvancedPageFactoryTest.java)
and the cricket [`InningsTest.sixBallsMakeAnOver`](../../src/test/java/io/github/logeshlodi/extentreports/reports/cricket/InningsTest.java)
use `SoftAssertions` to check the score, the overs and both batters' runs and balls together.

### Common mistake

Forgetting `softly.assertAll()`. Without it the soft assertions record failures and then nothing
happens: the test passes.

## Idea: data-driven tests (step 10)

### What it is

One test method that runs once for each row of data. TestNG gives it the rows through a method
marked `@DataProvider`.

### Why we need it

Five batters, five near-identical tests? No: one test and five rows. Adding a case becomes adding a
row, not writing code.

### Cricket comparison

A bowling machine loaded with a list of deliveries. The batter plays the same shot drill once for
each ball in the list.

### In this repository

- [`SauceDemoLoginTest.invalidLoginDataDriven`](../../src/test/java/io/github/logeshlodi/extentreports/tests/SauceDemoLoginTest.java):
  three wrong logins, three rows.
- [`StrikeRateTest.matchesTheBattingCard`](../../src/test/java/io/github/logeshlodi/extentreports/reports/cricket/StrikeRateTest.java):
  the rows come from a CSV file, one per batter. No browser needed:
  `./mvnw test -Dtest=StrikeRateTest`.

`TestListener` puts each row's values in the report entry's name, so the rows are told apart.

### Common mistake

Putting real passwords in the data. The Sauce Demo logins here are the public demo users the site
prints on its own login page. Real secrets come from environment variables, never from test data.

## Try it yourself

1. In `batting-card.csv`, add a sixth batter with runs, balls and the right strike rate. Run
   `StrikeRateTest` and find the new row in the output.
2. In `InningsTest.sixBallsMakeAnOver`, change two expected values to wrong ones and run it. How
   many failures does the message list?
3. Run `./mvnw test -Dtest=UpdateProfileTest -Dsite=local -Dheadless=false` and watch the loader the
   test waits for.

## Quiz

1. What does `@FindAll` do that `@FindBys` does not?
   <details><summary>Answer</summary><code>@FindAll</code> returns elements that match any of its locators (OR). <code>@FindBys</code> chains them: an element inside an element (AND).</details>
2. Why is a component's locator safer than a page's?
   <details><summary>Answer</summary>It searches only inside the component's root element, so it cannot match something with the same locator in another part of the page.</details>
3. What happens if you forget `assertAll()`?
   <details><summary>Answer</summary>The soft assertions collect the failures but never report them, so the test passes.</details>
4. Why is the implicit wait set to zero here?
   <details><summary>Answer</summary>So only explicit waits wait. Mixing both makes timeouts add up and hard to predict.</details>

## Summary

- Page objects hold locators and actions; tests hold intent and assertions.
- Wait for a condition, never for a fixed time.
- Components search only inside their own root.
- Soft assertions report every wrong value; do not forget `assertAll()`.
- One data-driven test, many rows.

## Next

[Chapter 3: reporting and the framework](03-reporting-and-the-framework.md). Interview questions on
page objects and waits are in [interview-prep.md](../interview-prep.md#1-page-object-model-and-pagefactory).
