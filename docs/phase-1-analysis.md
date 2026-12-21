# Phase 1 analysis and Phase 2 foundation

DemoBlaze E-Commerce End-to-End Automation Testing Framework

## 1. Lecture material findings (Introduction to Selenium)

What the lecture actually teaches, and how this project uses it:

| Lecture topic | Used in this project |
|---|---|
| Selenium 4, W3C WebDriver protocol, browser drivers | Selenium 4.54.0, ChromeDriver / FirefoxDriver |
| 8 locator strategies (id, name, className, css, linkText, partialLinkText, tagName, xpath) | `By.id` and `By.cssSelector` first, XPath only when nothing else works |
| WebElement commands: `sendKeys`, `click`, `getText`, `clear`, `isDisplayed`, `isEnabled`, `getAttribute` | Used inside page classes |
| Step guide: open browser, navigate to base URL, maximize, get title, find elements, act, quit | Mirrors `BaseTest.setUp()` / `tearDown()` exactly |
| Strategy: automate the right tests, keep tests independent, test-data strategy, CI early, reporting | Fresh browser per test, config file, GitHub Actions in Phase 5 |
| TestNG annotations and their order (BeforeSuite ... AfterSuite) | `@BeforeMethod` / `@AfterMethod` now; others only where needed |
| `@Test` attributes: description, priority, groups, enabled, timeOut, dependsOnMethods | `description`, `priority`, `groups` used |
| Hard assert vs soft assert | `Assert` (hard) by default, `SoftAssert` for multi-field checks like cart rows |
| testng.xml with suites, tests, groups | `testng.xml` at project root, run by Maven |
| TestNG default reports | `target/surefire-reports/index.html` and `emailable-report.html` |
| Page Object Model: one class per page, locators via `By`, separation of tests and page code | Implemented: `pages/` vs `tests/` |
| Page Factory (`@FindBy`, `PageFactory.initElements`) | Not used, see below |
| **TestNG Project Structure slide** | Followed (see section 3) |

### POM, Page Factory and Factory Method are three different things

* **Page Object Model** (required): a design pattern. One class per page that owns its locators and actions. The lecture's "POM" column finds elements with `By`.
* **Page Factory** (in the lecture): a Selenium helper class that fills `@FindBy` fields through `PageFactory.initElements()`. It is a way of *implementing* POM, not a separate design pattern.
* **Factory Method Pattern** (not required, not in this lecture): a GoF creational pattern, for example a `BrowserFactory` interface with `ChromeFactory` / `FirefoxFactory` subclasses. Not used.

Decision: plain POM with `By` locators, as in the lecture's POM column. Page Factory is skipped because DemoBlaze builds its product grid and cart table with JavaScript after page load, and lazily proxied `@FindBy` elements in that situation are a common source of `StaleElementReferenceException`. Using `By` with explicit waits is simpler and is also what the Selenium docs recommend.

## 2. Existing project analysis

* Maven project `org.example:E2E_Testing:1.0-SNAPSHOT`, created by IntelliJ.
* Java 25 (`maven.compiler.source/target` = 25), UTF-8. Kept unchanged.
* No dependencies or plugins before this phase.
* `src/main/java/org/example/Main.java`: IntelliJ hello world using Java 25 features (instance `main`, `IO.println`). Left untouched; it can be deleted later if you want a test-only project.
* No `src/test` folder, no `testng.xml`, no `.gitignore`, no Git config seen in the uploaded folder.

## 3. Project directory structure (from the lecture slide)

```
E2E_Testing/
├── pom.xml                      dependencies + Surefire plugin
├── testng.xml                   suite, tests, groups
├── .gitignore                   target/, test-output/, .idea/
├── docs/                        analysis, test plan
└── src/
    ├── main/java/org/example/Main.java      (existing, untouched)
    └── test/
        ├── java/org/example/
        │   ├── base/        BaseTest.java          driver setup/teardown
        │   ├── pages/       HomePage.java ...      page objects
        │   ├── config/      ConfigReader.java      reads config.properties
        │   ├── tests/       HomePageTest.java ...  test classes
        │   ├── utils/       WaitUtils/AlertUtils   (Phase 3, only if needed)
        │   ├── listeners/   TestListener.java      (Phase 4)
        │   └── dataproviders/ LoginDataProvider    (Phase 4)
        └── resources/
            ├── config.properties   base URL, browser, headless, wait time
            └── test-data/          (Phase 4, only if data files are useful)
```

Package root is `org.example` (the existing groupId) instead of the slide's `com/yourcompany`. Folders are created only when they get their first class. The slide's `utils/DriverManager.java` is folded into `BaseTest`, since a single class is enough for one-browser-per-test.

## 4. Maven dependencies

| Dependency | Version | Why | Used by |
|---|---|---|---|
| `org.seleniumhq.selenium:selenium-java` (test) | 4.54.0 | WebDriver API, Chrome/Firefox drivers, waits. Bundles **Selenium Manager**, which finds or downloads the right chromedriver/geckodriver automatically | `BaseTest`, every page class |
| `org.testng:testng` (test) | 7.12.0 | Annotations, assertions, testng.xml, listeners, HTML reports | Every test class, `BaseTest` |
| `maven-surefire-plugin` (build plugin) | **3.5.6** | Runs tests on `mvn test` and reads `testng.xml` | `pom.xml` |

Not added: **WebDriverManager** (Selenium Manager already does driver management, since Selenium 4.6), **Allure** (decide in Phase 4 after seeing the TestNG reports). Both versions need Java 11+, so they work on Java 25.

**Surefire version note (found by running it):** Surefire 3.6.x refuses `suiteXmlFiles` because it now runs TestNG through the JUnit Platform, which cannot read testng.xml. Since the lecture teaches testng.xml, the pom pins Surefire to the latest 3.5.x (3.5.6).

## 5. Page Object Model architecture (planned)

| Page class | Covers |
|---|---|
| `HomePage` | Logo, nav bar, categories (Phones / Laptops / Monitors), product grid, open product |
| `SignUpModal` | Sign-up modal: `#sign-username`, `#sign-password`, Sign up button |
| `LoginModal` | Log-in modal: `#loginusername`, `#loginpassword`, Log in button |
| `NavBar` (header component) | `#login2`, `#signin2`, `#logout2`, `#nameofuser`, `#cartur` |
| `ProductPage` | Product name, price, description, Add to cart |
| `CartPage` | `#tbodyid` rows, Delete links, `#totalp`, Place Order |
| `OrderModal` | `#name`, `#country`, `#city`, `#card`, `#month`, `#year`, Purchase, confirmation |

The header and modals are components, matching the lecture POM diagram (Home Page split into Header / Main / Footer page objects).

## 6. TestNG lifecycle

```
@BeforeSuite   (not needed yet)
  @BeforeClass (not needed yet)
    @BeforeMethod  BaseTest.setUp(): read config, start browser, maximize, open base URL
      @Test        the scenario, using page objects + assertions
    @AfterMethod   BaseTest.tearDown(alwaysRun = true): driver.quit()
```

A new browser per test method keeps tests independent (no shared login or cart). It costs a few seconds per test, which is fine at this suite size.

## 7. DemoBlaze: verified behaviour

Read from the live site's HTML and `js/index.js`, `js/cart.js`, `js/prod.js` on 2026-12-10.

* Title `STORE`. Products load by JavaScript into `#tbodyid`; categories call `byCat('phone' | 'notebook' | 'monitor')`.
* Most feedback is a **native JavaScript alert**, handled with `driver.switchTo().alert()`:
  * Sign up: `Sign up successful.`, `This user already exist.`, `Please fill out Username and Password.`
  * Log in: `User does not exist.`, `Wrong password.`, `Please fill out Username and Password.`
  * Add to cart: `Product added` / `Product added.`
  * Checkout with empty name or card: `Please fill out Name and Creditcard.`
* Successful login shows `#nameofuser` with `Welcome <username>` and `#logout2`.
* Purchase success is a SweetAlert dialog (HTML, not a native alert) titled `Thank you for your purchase!`, showing Id, Amount, Card, Name, Date; OK goes back to index.html.

### Known limitations of the application (not invented rules)

* Checkout only validates **Name** and **Credit card**; Country, City, Month, Year are optional and the card number is never format-checked.
* No password rules, no username length rules, no email field. So BVA/EP on sign-up is limited to empty / whitespace / long / special-character inputs, and we can only assert what the alert says.
* The confirmation date uses JavaScript `getMonth()` (zero-based), so the month shown is one less than the real month. A real bug worth reporting in the test plan.
* Sign-up writes permanent users to a shared public database, so tests must generate unique usernames (e.g. timestamp suffix).
* The cart is server-side per user / per cookie, and deletes are asynchronous, so cart tests need explicit waits.
* It is a public demo site, so outages or slowness can fail tests that are otherwise correct.

## 8. Test scenarios (summary, full test case table comes in Phase 6)

| ID | Module | Scenario | Type | Priority |
|---|---|---|---|---|
| HP-01 | Home | Page opens with title STORE | Smoke | High |
| HP-02 | Home | Logo and products are shown | Smoke | High |
| HP-03 | Home | Each category filters the product list | Functional | Medium |
| REG-01 | Sign up | New unique user signs up | Positive | High |
| REG-02 | Sign up | Existing username is rejected | Negative | High |
| REG-03 | Sign up | Empty username and/or password (EP) | Negative | Medium |
| LOG-01 | Log in | Valid user logs in, Welcome shown | Positive / E2E | High |
| LOG-02 | Log in | Unknown username | Negative | High |
| LOG-03 | Log in | Wrong password | Negative | High |
| LOG-04 | Log in | Empty fields (DataProvider) | Negative | Medium |
| LOG-05 | Log in | Logout returns to logged-out nav | Functional | Medium |
| PRD-01 | Product | Name and price on detail page match the card | Functional | High |
| CRT-01 | Cart | Add one product, it appears in cart | Positive | High |
| CRT-02 | Cart | Add two products, total equals sum | Functional | High |
| CRT-03 | Cart | Add same product twice, two rows | BVA-style | Medium |
| CRT-04 | Cart | Delete a product, total updates | Functional | High |
| ORD-01 | Checkout | Full purchase, confirmation shown | E2E | High |
| ORD-02 | Checkout | Empty name / card rejected | Negative | High |
| SES-01 | Session | Login survives page refresh | Session | Medium |
| SES-02 | Session | Cart kept after navigating away and back | Session | Medium |

Risk-based ordering: checkout, cart and login come first because they carry the most business risk.

## 9. Cross-browser approach (no Factory Method)

A `switch` on the `browser` setting inside `BaseTest.setUp()` creates `ChromeDriver` or `FirefoxDriver` with their options. The value comes from `config.properties` and can be overridden: `mvn clean test -Dbrowser=firefox`. In Phase 4, testng.xml can pass the browser per `<test>` with `@Parameters` to run both in one suite.

**Update (Phase 4 Part 3):** the cross-browser suite uses **Chrome and Edge** instead of Firefox (user's choice: Edge is preinstalled on Windows). `testng.xml` passes `browser` per `<test>`; `BaseTest.setUp(@Optional String browser)` falls back to `config.properties` / `-Dbrowser` when a class runs on its own. The `firefox` case is kept in the switch but is not part of the suite. Note: Edge and Chrome both use the Chromium engine, so this run catches driver and browser-version differences rather than rendering-engine differences.

## 10. Reporting

TestNG's built-in reports first (`target/surefire-reports/index.html`, `emailable-report.html`). Phase 4 adds an `ITestListener` that logs pass/fail/skip and saves a screenshot on failure to `screenshots/<TestName>_<timestamp>.png`. Allure only if you want it after that.

## 11. GitHub Actions plan (Phase 5)

Trigger on push and pull request to main; `actions/checkout`, `actions/setup-java` (Temurin 25, Maven cache), Chrome preinstalled on `ubuntu-latest`, run `mvn -B clean test -Dheadless=true`, upload `target/surefire-reports` and `screenshots/` with `actions/upload-artifact` even when tests fail.
