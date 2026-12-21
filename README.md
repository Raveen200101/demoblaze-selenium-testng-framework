# DemoBlaze E-Commerce End-to-End Automation Testing Framework

UI end-to-end test automation for the [DemoBlaze](https://www.demoblaze.com/) demo store, built with **Java, Selenium WebDriver, TestNG and Maven** using the **Page Object Model (POM)**.

The suite covers the main customer journey: browsing products, signing up, logging in, managing the cart, placing an order and moving around the site. It runs **47 tests in Chrome and the same 47 in Edge** (94 test runs), and it found **3 defects** in the application.

## Highlights

- **Page Object Model** with plain `By` locators: page classes hold locators and actions, test classes hold scenarios and assertions.
- **Explicit waits only** (no `Thread.sleep`, no implicit wait), matched to how DemoBlaze loads data with AJAX.
- **Independent tests:** every test gets a new browser, and tests that need an account sign up a new unique user.
- **Data-driven tests** with TestNG `@DataProvider`.
- **TestNG listener** that logs every result and takes a **screenshot on failure**, linked in the HTML report.
- **Cross-browser:** Chrome and Edge from one `testng.xml`, using TestNG `@Parameters`.
- **Configurable:** base URL, browser, headless mode and wait time in `config.properties`, each overridable with `-D` on the command line.
- **Documented:** test plan, 49 written test cases and 3 defect reports in [`docs/`](docs).

## Tech stack

| Tool | Version | Purpose |
|---|---|---|
| Java | 25 | Language |
| Maven | 3.9+ | Build and dependency management |
| Selenium WebDriver | 4.55.0 | Browser automation; Selenium Manager downloads the browser drivers |
| TestNG | 7.12.0 | Test framework: annotations, assertions, groups, DataProviders, listeners, reports |
| Maven Surefire | 3.5.6 | Runs `testng.xml` on `mvn test` (pinned: 3.6+ no longer accepts `suiteXmlFiles`) |
| Browsers | Chrome, Microsoft Edge | Cross-browser run |

Only two dependencies are declared (`selenium-java`, `testng`), both with `test` scope.

## Test coverage

| Module | Test class | Test runs | What is checked |
|---|---|---|---|
| Home page | `HomePageTest` | 2 | Title, logo, product list |
| Product browsing | `ProductTest` | 6 | Categories (data-driven), product details, navigation back home |
| User authentication | `SignUpTest`, `LoginTest` | 13 | Sign up, duplicate user, empty fields, login, wrong password, unknown user, logout, refresh |
| Shopping cart | `CartTest` | 7 | Add one or more products, same product twice, delete, totals, cart kept after re-login |
| Checkout | `CheckoutTest` | 9 | Purchase, order total, required fields, missing fields (data-driven), cart emptied, close form |
| Session and navigation | `NavigationTest` | 10 | Back/Forward, nav links, login state across pages, guest cart, logout, contact form |
| **Total** | | **47 per browser** | 2 more tests are disabled because they reproduce known defects |

Positive and negative cases are both covered, for example wrong passwords, empty required fields and duplicate usernames. Full details: [`docs/test-cases.md`](docs/test-cases.md).

## Defects found

| ID | Summary | Severity | Test |
|---|---|---|---|
| DEMO-BUG-01 | Order confirmation shows the previous month (`getMonth()` without `+ 1`) | Minor | ORD-10 (disabled, reproduces the bug) |
| DEMO-BUG-02 | Contact form accepts empty input and never sends the message | Major | CON-02 (documents current behaviour) |
| DEMO-BUG-03 | After logout, browser Back shows the old logged-in page | Minor | SES-06 (disabled, reproduces the bug) |

Full defect reports are in [`docs/test-cases.md`](docs/test-cases.md). A disabled test can be switched on with `enabled = true` to reproduce its defect.

## Project structure

```
E2E_Testing/
├── pom.xml                         dependencies and Surefire plugin
├── testng.xml                      suite: 6 modules x 2 browsers, listener
├── docs/
│   ├── test-plan.md                scope, approach, environments, risks
│   ├── test-cases.md               all test cases and defect reports
│   └── phase-1-analysis.md         analysis of the site and design decisions
└── src/test/
    ├── java/org/example/
    │   ├── base/BaseTest           opens and closes the browser for every test
    │   ├── config/ConfigReader     reads config.properties (-D overrides)
    │   ├── pages/                  page objects: HomePage, ProductPage, CartPage,
    │   │                           NavBar, SignUpModal, LoginModal, OrderModal,
    │   │                           OrderConfirmation, ContactModal
    │   ├── tests/                  test classes (scenarios + assertions)
    │   ├── dataproviders/          TestDataProvider (@DataProvider methods)
    │   ├── listeners/              TestListener (logging + failure screenshots)
    │   └── utils/                  AlertUtils, ScreenshotUtils, TestDataUtils
    └── resources/
        └── config.properties       base URL, browser, headless, wait time
```

## Design decisions

| Decision | Reason |
|---|---|
| POM with `By` locators, no PageFactory | DemoBlaze builds its pages with JavaScript, so elements are re-created often. Looking elements up when they are used avoids stale element errors. |
| Modals and the nav bar as their own classes | Sign up, Log in, Place order and Contact are pop-ups shared by several pages, so they are components rather than pages. |
| Browser chosen with a `switch` in `BaseTest` | Simple and enough for three browsers. No Factory Method or extra classes. |
| Explicit waits matched to the page | `stalenessOf` when a category reloads the list, `alertIsPresent` for JavaScript alerts, `jQuery.active == 0` for the cart, the SweetAlert `visible` class for the order confirmation. |
| New user per test | DemoBlaze keeps every account and cart on a shared server, so reusing a user would make tests depend on each other. |
| Known defects kept as disabled tests | The suite stays green while the bug is still documented and can be reproduced. |
| Retry on the "Place Order" click | With a visible window, the site sometimes ignores the first click. The test clicks again (max 3 tries), still using a real click. |

## Running the tests

Requirements: Java 25, Maven, Chrome and Edge. Drivers are downloaded automatically by Selenium Manager.

```bash
mvn clean test                                      # full suite: Chrome, then Edge
mvn clean test -Dheadless=true                      # full suite without browser windows
mvn clean test -Dtest=CheckoutTest                  # one class (browser from config.properties)
mvn clean test -Dtest=CheckoutTest -Dbrowser=edge   # one class in Edge
```

In IntelliJ IDEA: right-click `testng.xml` and choose **Run** for the full suite, or run a single test class with its green ▶ icon.

A full run takes about 8 minutes, because DemoBlaze's server takes a few seconds per request and every test runs in two browsers.

## Reports and screenshots

| Output | Location |
|---|---|
| TestNG HTML report | `target/surefire-reports/index.html` (after `mvn test`) |
| Summary report | `target/surefire-reports/emailable-report.html` |
| Console log | `[START]`, `[PASS]`, `[FAIL]` with the reason, and a summary per module and browser |
| Failure screenshots | `screenshots/<Class>_<method>[_<testId>]_<browser>_<timestamp>.png` |

Screenshots are taken only when a test fails during a `testng.xml` run, and the folder is in `.gitignore`.

## Known limitations

- DemoBlaze is a shared public demo site. It can be slow or briefly unavailable, which can cause timeouts that are not product bugs. The wait limit is 30 seconds (`explicitWaitSeconds`).
- Every run creates new user accounts on DemoBlaze, because the site has no way to delete them.
- Chrome and Edge both use the Chromium engine. Firefox is supported in `BaseTest` but is not part of the suite.
- The listener is registered in `testng.xml`, so running a single class from the IDE takes no screenshots.
- No CI pipeline: tests are run locally.

## Author

<!-- Add your name and links, for example: Your Name · [LinkedIn](https://linkedin.com/in/...) · [GitHub](https://github.com/...) -->
QA automation portfolio project.
