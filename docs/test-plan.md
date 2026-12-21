# Test plan: DemoBlaze UI end-to-end automation

| Item | Value |
|---|---|
| Application under test | DemoBlaze demo store, https://www.demoblaze.com/ |
| Test level | System / end-to-end, through the user interface |
| Test type | Functional (positive and negative), navigation and session, cross-browser |
| Framework | Java 25, Selenium WebDriver 4.55.0, TestNG 7.12.0, Maven, Page Object Model |
| Test cases | [`test-cases.md`](test-cases.md) (49 cases: 47 automated and enabled, 2 disabled for known defects) |

## 1. Objective

Check that a customer can complete the main shopping journey on DemoBlaze: browse products, create an account, log in, fill and edit the cart, place an order and log out. Report any behaviour that differs from what a customer would expect, and give the team an automated regression suite that can be re-run at any time.

## 2. Scope

### In scope

| Module | Features |
|---|---|
| Home page | Page title, logo, product list |
| Product browsing | Phones / Laptops / Monitors categories, product detail page (name, price, description), return to home |
| User authentication | Sign up (new user, existing user, empty fields), log in (valid, unknown user, wrong password, empty fields), log out, login kept after refresh |
| Shopping cart | Add one, two and the same product twice, delete products, cart total, empty cart, cart kept after logging in again |
| Checkout | Order form total, purchase with all or only required fields, missing required fields, confirmation details, cart emptied after purchase, closing the form |
| Session and navigation | Browser Back / Forward / Refresh, nav bar links, login state across pages, guest cart, logout behaviour, contact form |

### Out of scope

| Item | Reason |
|---|---|
| Pagination (Next / Previous) and the About us video | Low risk for the purchase journey |
| Payment processing | DemoBlaze has no real payment; the card number is not checked |
| Performance, load and security testing | Need other tools and permission to load a shared public site |
| API testing | This project tests through the UI only |
| Mobile browsers and responsive layout | Desktop browsers only |
| Visual / layout comparison | Needs screenshot-comparison tooling |
| Firefox and Safari | Chrome and Edge were chosen; Firefox support exists in `BaseTest` but is not in the suite |

## 3. Test approach

1. **Analysis.** The live site, its JavaScript and its API responses were studied to find the real messages, prices and rules (for example, checkout only requires Name and Credit card). Expected results come only from the live application, never from guesses.
2. **Test design.** Test cases were written per module with ID, preconditions, steps, data, expected result, priority and type. Techniques used:
   - Equivalence partitioning: empty versus filled fields, optional versus required checkout fields.
   - Boundary values where the application defines one: cart going from 1 item to 0.
   - State transition: logged out → logged in → logged out, cart before and after purchase.
   - Error guessing: duplicate usernames, browser Back after logout, empty contact form.
3. **Automation.** Every test case is automated with Selenium and TestNG using the Page Object Model:
   - One fresh browser per test and a new unique user per test, so tests never depend on each other.
   - Explicit waits for each kind of page change; no fixed sleeps.
   - Data-driven tests (`@DataProvider`) for cases that differ only in input.
   - A TestNG listener for result logging and failure screenshots.
4. **Execution.** The full suite runs from `testng.xml` in Chrome and then Edge, locally from IntelliJ or with `mvn clean test`.
5. **Defect handling.** Failures are investigated before being reported. A failure caused by the test itself (for example a timing problem) is fixed in the framework. A real application defect gets a defect report and a test that reproduces it.

## 4. Test environment

| Item | Value |
|---|---|
| Operating system | Windows 11 (development); Linux headless also used for verification |
| Browsers | Google Chrome and Microsoft Edge, version 159 |
| Drivers | Downloaded automatically by Selenium Manager |
| Java / build | Java 25, Maven, Surefire 3.5.6 |
| Test data | Usernames generated per test (`qa_<timestamp>_<random>`), password `Test@12345`, test card number `4111111111111111`, fixed products and prices from the live catalogue |
| Configuration | `src/test/resources/config.properties`: base URL, browser, headless, explicit wait (30 s) |

## 5. Entry and exit criteria

**Entry criteria**
- DemoBlaze is reachable and the home page lists products.
- Java, Maven, Chrome and Edge are installed.
- The project compiles (`mvn test-compile`).

**Exit criteria**
- All enabled tests have been run in both browsers.
- Every failure has been investigated and is either fixed (test problem) or reported as a defect (application problem).
- Each open defect has a report and a test that reproduces it.

## 6. Risks and mitigation

| Risk | Impact | Mitigation |
|---|---|---|
| DemoBlaze is a shared public site and can be slow (3–6 s per request) | Timeouts that are not real bugs | Explicit waits with a 30 s limit that return as soon as the condition is met |
| Accounts and carts are stored on a shared server and cannot be deleted | Tests could see each other's data | A new unique user per test |
| Pages and lists are rebuilt by JavaScript | Stale element errors | Locators looked up when used (no PageFactory); waits for staleness and for AJAX to finish |
| Pop-ups ignore clicks during their open/close animation | Flaky tests | Wait for the pop-up's visible state; page reload or click retry where the site ignores clicks |
| The site can change at any time | Expected results go out of date | Expected values checked against the live site; category tests check presence and absence rather than exact counts |

## 7. Results

Last full run: **94 test runs, 94 passed, 0 failed** (47 in Chrome + 47 in Edge, headless), 2 tests disabled for known defects.

| Module | Tests per browser |
|---|---|
| Home page | 2 |
| Product browsing | 6 |
| User authentication | 13 |
| Shopping cart | 7 |
| Checkout | 9 |
| Session and navigation | 10 |
| **Total** | **47** |

## 8. Defect summary

| ID | Summary | Severity / Priority | Status |
|---|---|---|---|
| DEMO-BUG-01 | Order confirmation shows the previous month | Minor / Medium | Open; reproduced by ORD-10 (disabled) |
| DEMO-BUG-02 | Contact form accepts empty input and never sends the message | Major / Medium | Open; current behaviour checked by CON-02 |
| DEMO-BUG-03 | Browser Back after logout shows the old logged-in page | Minor / Low | Open; reproduced by SES-06 (disabled) |

Full reports with steps, expected and actual results are in [`test-cases.md`](test-cases.md).

## 9. Deliverables

| Deliverable | Location |
|---|---|
| Test plan | `docs/test-plan.md` |
| Test cases and defect reports | `docs/test-cases.md` |
| Analysis and design decisions | `docs/phase-1-analysis.md` |
| Automation code | `src/test/java/org/example/` |
| Suite definition | `testng.xml` |
| Run reports | `target/surefire-reports/` (generated, not committed) |
| Failure screenshots | `screenshots/` (generated, not committed) |
