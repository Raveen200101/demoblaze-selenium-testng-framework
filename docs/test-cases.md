# Test cases

Application under test: https://www.demoblaze.com/
Expected results are based on the live application, checked on 2026-12-10.

Common precondition for every test: a new browser session is started (maximized, or 1920x1080 when headless) and opened on the DemoBlaze home page (`BaseTest.setUp`). The suite runs every test in Chrome and in Edge. The browser is closed after each test (`BaseTest.tearDown`).

## Module: Home page (`HomePageTest`, testng.xml test "Home Page")

| ID | Title | Preconditions | Steps | Test data | Expected result | Priority | Type | Automated method |
|---|---|---|---|---|---|---|---|---|
| HP-01 | Home page opens with the correct title | Home page opened | 1. Read the browser tab title | – | Title is `STORE` | High | Smoke, Positive | `homePageTitleIsStore` |
| HP-02 | Brand logo and products are displayed | Home page opened | 1. Wait for the logo<br>2. Wait for the product grid | – | PRODUCT STORE logo is visible and at least one product is listed | High | Smoke, Positive | `homePageShowsLogoAndProducts` |

## Module: Product browsing and details (`ProductTest`, testng.xml test "Product Browsing")

| ID | Title | Preconditions | Steps | Test data | Expected result | Priority | Type | Automated method |
|---|---|---|---|---|---|---|---|---|
| HP-03a | Phones category shows phones only | Home page opened | 1. Click **Phones** in CATEGORIES<br>2. Wait for the old list to disappear and the new list to load<br>3. Read product names | Category: Phones | List contains `Samsung galaxy s6`; does not contain `MacBook Pro` | Medium | Functional, Equivalence Partitioning (category = phone) | `phonesCategoryShowsPhones` |
| HP-03b | Laptops category shows laptops only | Home page opened | 1. Click **Laptops**<br>2. Wait for the new list<br>3. Read product names | Category: Laptops | List contains `MacBook Pro`; does not contain `Samsung galaxy s6` | Medium | Functional, Equivalence Partitioning (category = notebook) | `laptopsCategoryShowsLaptops` |
| HP-03c | Monitors category shows monitors only | Home page opened | 1. Click **Monitors**<br>2. Wait for the new list<br>3. Read product names | Category: Monitors | List contains `Apple monitor 24` and `ASUS Full HD`; does not contain `Samsung galaxy s6` | Medium | Functional, Equivalence Partitioning (category = monitor) | `monitorsCategoryShowsMonitors` |
| PRD-01 | Product page details match the home page card | Home page opened | 1. Read the price on the `Samsung galaxy s6` card<br>2. Click the product name<br>3. Read name, price, description on the product page<br>4. Check Add to cart button | Product: Samsung galaxy s6 | URL contains `prod.html`; name is `Samsung galaxy s6`; price equals the card price (`$360`); description is not empty; **Add to cart** is visible | High | Smoke, Functional, Positive | `productDetailsMatchHomePageCard` |
| PRD-02 | Open a product from a category | Home page opened | 1. Click **Laptops**<br>2. Read the `MacBook Pro` card price<br>3. Open `MacBook Pro`<br>4. Read name and price | Category: Laptops, Product: MacBook Pro | Name is `MacBook Pro`; price equals the card price (`$1100`) | Medium | Functional, End-to-End navigation | `openLaptopFromCategory` |
| PRD-03 | Logo on a product page returns to the home page | Home page opened | 1. Open `Nokia lumia 1520`<br>2. Wait for the product page to load<br>3. Click the PRODUCT STORE logo | Product: Nokia lumia 1520 | Home page is shown: title `STORE` and products listed | Medium | Navigation, Regression | `logoReturnsToHomePage` |

### Notes

* Category checks use one product that must be present and one from another category that must be absent, instead of exact counts, so the tests do not break if DemoBlaze adds a product.
* The home page shows 9 products per page (pagination with Next / Previous), so only products on the first page are used for home page tests.
* Catalogue quirk found while checking the API: the product `Sony vaio i7` has a trailing newline in its name. It is not used as test data.

## Module: User authentication (`SignUpTest`, `LoginTest`, testng.xml test "User Authentication")

Expected messages are taken from DemoBlaze's `register()` and `logIn()` JavaScript functions. Usernames are generated as `qa_<timestamp>_<random>` because DemoBlaze keeps every account permanently in a shared database. Default password: `Test@12345`.

| ID | Title | Preconditions | Steps | Test data | Expected result | Priority | Type | Automated method |
|---|---|---|---|---|---|---|---|---|
| REG-01 | Sign up with a new username | Home page opened | 1. Click **Sign up**<br>2. Enter username and password<br>3. Click **Sign up** | New unique username | Alert `Sign up successful.`; modal closes | High | Smoke, Positive | `signUpWithNewUser` |
| REG-02 | Sign up with an existing username | A user with that name exists (created in the test, then page reloaded) | 1. Click **Sign up**<br>2. Enter the existing username<br>3. Click **Sign up** | Username created in the precondition | Alert `This user already exist.` | High | Negative | `signUpWithExistingUser` |
| REG-03 | Sign up with an empty username | Home page opened | 1. Open Sign up<br>2. Leave username empty, enter password<br>3. Click Sign up | `""` / `Test@12345` | Alert `Please fill out Username and Password.` | Medium | Negative, EP (empty partition) | `signUpWithEmptyUsername` |
| REG-04 | Sign up with an empty password | Home page opened | 1. Open Sign up<br>2. Enter username, leave password empty<br>3. Click Sign up | unique / `""` | Alert `Please fill out Username and Password.` | Medium | Negative, EP (empty partition) | `signUpWithEmptyPassword` |
| LOG-01 | Log in with valid credentials | User signed up in the test | 1. Click **Log in**<br>2. Enter username and password<br>3. Click **Log in** | Created user / `Test@12345` | Page reloads; nav shows `Welcome <username>` and **Log out**; **Log in** and **Sign up** hidden | High | Smoke, Positive, E2E | `loginWithValidCredentials` |
| LOG-02 | Log in with an unknown username | Home page opened | 1. Open Log in<br>2. Enter a username that was never registered<br>3. Click Log in | New unique username | Alert `User does not exist.` | High | Negative | `loginWithUnknownUser` |
| LOG-03 | Log in with a wrong password | User signed up in the test | 1. Open Log in<br>2. Enter the username with a wrong password<br>3. Click Log in | Created user / `Wrong@999` | Alert `Wrong password.` | High | Negative | `loginWithWrongPassword` |
| LOG-04a | Log in with an empty username | Home page opened | 1. Open Log in<br>2. Leave username empty<br>3. Click Log in | `""` / `Test@12345` | Alert `Please fill out Username and Password.` | Medium | Negative, EP | `loginWithEmptyUsername` |
| LOG-04b | Log in with an empty password | Home page opened | 1. Open Log in<br>2. Leave password empty<br>3. Click Log in | `qa_any_user` / `""` | Alert `Please fill out Username and Password.` | Medium | Negative, EP | `loginWithEmptyPassword` |
| LOG-05 | Log out | User signed up and logged in | 1. Click **Log out** | Created user | Home page; **Log in** and **Sign up** shown; Welcome hidden | Medium | Functional | `logoutReturnsToLoggedOutState` |
| SES-01 | Login survives a page refresh | User signed up and logged in | 1. Refresh the browser | Created user | `Welcome <username>` is still shown | Medium | Session | `loginSurvivesPageRefresh` |

### Observations

* Login success has no alert: DemoBlaze reloads the page and shows the user in the nav bar. Login failure and all sign-up results use native JavaScript alerts.
* After a successful sign-up, the Sign up link does not reopen the modal for a few seconds (Bootstrap is still finishing its close animation). REG-02 reloads the page after creating its user so the second attempt starts cleanly.
* DemoBlaze has no password or username rules (length, characters), so there are no boundary tests for them: the application defines no boundaries to test.

## Module: Shopping cart (`CartTest`, testng.xml test "Shopping Cart")

Expected results come from DemoBlaze's `addToCart()`, cart page and `deleteItem()` JavaScript and the live catalogue (Samsung galaxy s6 = 360, Nokia lumia 1520 = 820). Every test signs up and logs in as a new user first, so the server-side cart always starts empty.

| ID | Title | Preconditions | Steps | Test data | Expected result | Priority | Type | Automated method |
|---|---|---|---|---|---|---|---|---|
| CRT-01 | Add one product to the cart | New user logged in | 1. Open the product<br>2. Click **Add to cart**<br>3. Open **Cart** | Samsung galaxy s6 | Alert `Product added.`; cart has 1 row `Samsung galaxy s6`, price 360; total 360 | High | Smoke, Positive | `addOneProduct` |
| CRT-02 | Add two different products | New user logged in | 1. Add Samsung galaxy s6<br>2. Add Nokia lumia 1520<br>3. Open Cart | 2 products | 2 rows; total equals the sum of the row prices (1180) | High | Functional | `addTwoDifferentProducts` |
| CRT-03 | Add the same product twice | New user logged in | 1. Open the product<br>2. Click Add to cart twice<br>3. Open Cart | Samsung galaxy s6 ×2 | 2 separate rows (no quantity field); total 720 | Medium | Functional, edge case | `addSameProductTwice` |
| CRT-04 | Delete a product | 2 products in the cart | 1. Click **Delete** on Samsung galaxy s6 | 2 products | Page reloads; only Nokia lumia 1520 left; total 820 | High | Smoke, Functional | `deleteProductUpdatesTotal` |
| CRT-05 | Delete the last product | 1 product in the cart | 1. Click **Delete** | Samsung galaxy s6 | No rows; no total shown | Medium | Functional, Boundary (1 → 0 items) | `deleteLastProductEmptiesCart` |
| CRT-06 | Cart is kept after logout and login | New user logged in with 1 product in the cart | 1. Log out<br>2. Log in again<br>3. Open Cart | Samsung galaxy s6 | Product is still in the cart | Medium | Session | `cartKeptAfterLogoutAndLogin` |
| CRT-07 | A new user starts with an empty cart | New user logged in | 1. Open Cart | – | No rows, no total; **Place Order** button shown | Low | Positive | `newUserHasEmptyCart` |

### Observations

* The add-to-cart alert differs by login state: `Product added.` (logged in) and `Product added` (guest, no full stop).
* The cart has no quantity field: adding the same product twice creates two rows.
* The cart is built by a chain of AJAX calls (one per product), and an empty cart shows no element at all. `CartPage` waits for `jQuery.active == 0`, meaning every request has finished, instead of waiting for a fixed time.

## Module: Checkout and order placement (`CheckoutTest`, testng.xml test "Checkout")

Expected behaviour comes from DemoBlaze's `purchaseOrder()` function: only **Name** and **Credit card** are required; Country, City, Month and Year are optional and the card number is not format-checked. Every test signs up and logs in as a new user and adds the products it needs. Form data: `Test User`, `Sri Lanka`, `Colombo`, `4111111111111111`, `12`, `2027`.

| ID | Title | Preconditions | Steps | Test data | Expected result | Priority | Type | Automated method |
|---|---|---|---|---|---|---|---|---|
| ORD-01 | Complete a purchase with all fields filled | Logged in, Samsung galaxy s6 in cart | 1. Click **Place Order**<br>2. Fill all 6 fields<br>3. Click **Purchase** | All fields | Pop-up `Thank you for your purchase!` showing `Amount: 360 USD`, the card number, the name and an Id | High | Smoke, E2E, Positive | `purchaseWithAllFields` |
| ORD-02 | Order form shows the cart total | Logged in, Samsung galaxy s6 + Nokia lumia 1520 in cart | 1. Read the cart total<br>2. Click **Place Order** | 2 products | Cart total 1180; form shows `Total: 1180` | High | Functional | `orderFormShowsCartTotal` |
| ORD-03 | Purchase with only the required fields | Logged in, 1 product in cart | 1. Place Order<br>2. Fill Name and Credit card only<br>3. Purchase | Name + Card | Purchase succeeds | Medium | Positive, EP (optional fields empty) | `purchaseWithRequiredFieldsOnly` |
| ORD-04 | Empty name is rejected | Logged in, 1 product in cart | 1. Place Order<br>2. Fill everything except Name<br>3. Purchase | Name `""` | Alert `Please fill out Name and Creditcard.` | High | Negative | `purchaseWithEmptyName` |
| ORD-05 | Empty credit card is rejected | Logged in, 1 product in cart | 1. Place Order<br>2. Fill everything except Credit card<br>3. Purchase | Card `""` | Alert `Please fill out Name and Creditcard.` | High | Negative | `purchaseWithEmptyCard` |
| ORD-06 | All fields empty is rejected | Logged in, 1 product in cart | 1. Place Order<br>2. Purchase with an empty form | All `""` | Alert `Please fill out Name and Creditcard.` | Medium | Negative, EP | `purchaseWithAllFieldsEmpty` |
| ORD-07 | Cart is emptied after a purchase | Logged in, 1 product in cart | 1. Complete a purchase<br>2. Click OK<br>3. Open Cart | All fields | Cart has no rows | High | Smoke, E2E, Regression | `cartIsEmptyAfterPurchase` |
| ORD-08 | OK returns to the home page | Logged in, 1 product in cart | 1. Complete a purchase<br>2. Click **OK** | All fields | URL is `index.html` and products are listed | Medium | Navigation | `okReturnsToHomePage` |
| ORD-09 | Closing the order form keeps the cart | Logged in, 1 product in cart | 1. Place Order<br>2. Click **Close** | – | Form closes; cart still has 1 product; Place Order still shown | Low | Negative, Functional | `closeOrderFormKeepsCart` |
| ORD-10 | Confirmation shows today's date | Logged in, 1 product in cart | 1. Complete a purchase<br>2. Read `Date` | All fields | Date is today as `d/M/yyyy` | Medium | Defect verification | `confirmationShowsTodaysDate` (**disabled**, known defect) |

### Defect found: DEMO-BUG-01, wrong month on the order confirmation

| Field | Value |
|---|---|
| Summary | Order confirmation shows the previous month in the date |
| Steps | Log in, add any product, Place Order, fill Name and Credit card, Purchase |
| Expected | `Date: 13/12/2026` (on 13 December 2026) |
| Actual | `Date: 13/11/2026` |
| Cause | `purchaseOrder()` uses JavaScript `date.getMonth()`, which returns 0–11; it needs `getMonth() + 1` |
| Severity / Priority | Minor / Medium (wrong data on a customer-facing receipt) |
| Evidence | ORD-10 fails with `expected [13/12/2026] but found [13/11/2026]` (reproduced 2026-12-13) |
| Automation | ORD-10 is kept with `enabled = false` so the suite stays green; set it to `true` to reproduce |

### Observations

* The confirmation is a SweetAlert pop-up (HTML), not a native JavaScript alert, so it is found with normal locators. Its OK button ignores clicks until the pop-up gets its `visible` class about 0.5 s after opening; `OrderConfirmation` waits for `.sweet-alert.visible`.
* Validation errors on the order form are native JavaScript alerts, handled with `AlertUtils`.
* With a visible browser window, the first click on **Place Order** is sometimes ignored and the form never opens (seen on Windows/Chrome). `CartPage.placeOrder()` waits 5 s for the form and clicks again if needed, up to 3 times. This is a test synchronisation fix, not an application defect.

## Module: Session and navigation (`NavigationTest`, testng.xml test "Session and Navigation")

Browser buttons are driven with `driver.navigate().back()`, `.forward()` and `.refresh()`. Tests that need an account sign up and log in as a new user first.

| ID | Title | Preconditions | Steps | Test data | Expected result | Priority | Type | Automated method |
|---|---|---|---|---|---|---|---|---|
| NAV-01 | Back from a product page returns home | Home page opened | 1. Open a product<br>2. Press browser **Back** | Samsung galaxy s6 | Home page with products; not on `prod.html` | Medium | Navigation | `backFromProductReturnsHome` |
| NAV-02 | Forward after Back reopens the product | Home page opened | 1. Open a product<br>2. Back<br>3. Forward | Samsung galaxy s6 | Product page shows `Samsung galaxy s6` | Low | Navigation | `forwardReopensProduct` |
| NAV-03 | Home link on the cart page | Home page opened | 1. Click **Cart**<br>2. Click **Home** | – | `index.html` with products | Medium | Navigation | `homeLinkFromCart` |
| NAV-04 | Cart link on a product page | Home page opened | 1. Open a product<br>2. Click **Cart** | Samsung galaxy s6 | `cart.html`; **Place Order** shown | Medium | Navigation | `cartLinkFromProductPage` |
| SES-02 | Login state is shown on every page | New user logged in | 1. Open a product<br>2. Open Cart | – | `Welcome <username>` on the product page and the cart page | High | Smoke, Session | `loginStateKeptAcrossPages` |
| SES-03 | Cart survives a refresh | New user logged in, 1 product in cart | 1. Refresh the cart page | Samsung galaxy s6 | Product still in the cart | Medium | Session | `cartSurvivesRefresh` |
| SES-04 | Guest can add to cart | Not logged in | 1. Open a product<br>2. Add to cart<br>3. Open Cart | Samsung galaxy s6 | Alert `Product added` (no full stop); product in the cart | Medium | Session, Positive | `guestCanAddToCart` |
| SES-05 | Logout ends the session | New user logged in, on a product page | 1. Log out<br>2. Back<br>3. Refresh | – | **Log in** shown, no Welcome | High | Smoke, Session, Security | `sessionEndedAfterLogout` |
| SES-06 | Back after logout shows a logged-out page | As SES-05 | 1. Log out<br>2. Back (no refresh) | – | No Welcome text | Medium | Defect verification | `backAfterLogoutShowsLoggedOutPage` (**disabled**, known defect) |
| CON-01 | Send a contact message | Home page opened | 1. Click **Contact**<br>2. Fill email, name, message<br>3. **Send message** | `qa.tester@example.com`, `QA Tester`, text | Alert `Thanks for the message!!`; form closes | Low | Positive | `sendContactMessage` |
| CON-02 | Empty contact form is accepted | Home page opened | 1. Click Contact<br>2. Send with all fields empty | all `""` | Alert `Thanks for the message!!` (current behaviour, see DEMO-BUG-02) | Low | Negative, defect documentation | `emptyContactFormIsAccepted` |

### Defect found: DEMO-BUG-02, contact form has no validation and sends nothing

| Field | Value |
|---|---|
| Summary | Contact form accepts empty input and does not send the message |
| Steps | Click **Contact**, leave all fields empty, click **Send message** |
| Expected | Required-field validation (at least email and message), and the message delivered |
| Actual | Alert `Thanks for the message!!` for empty input; `send()` only clears the fields, shows the alert and reloads the page. No request is made |
| Severity / Priority | Major / Medium (customer messages are silently lost) |
| Automation | CON-02 checks the current behaviour, so it passes; its failure message flags if DemoBlaze starts validating |

### Defect found: DEMO-BUG-03, logged-in page still shown after logout via Back

| Field | Value |
|---|---|
| Summary | After logging out, the browser Back button shows the previous page with "Welcome <user>" and "Log out" |
| Steps | Log in, open a product, click **Log out**, press browser **Back** |
| Expected | The page shows the logged-out state |
| Actual | The cached page shows `Welcome <username>` and **Log out**, although the login cookie has been deleted. Refreshing shows the correct logged-out state |
| Cause | The browser restores the page from its back/forward cache; DemoBlaze does not re-check the login state when a page is restored (for example on the `pageshow` event) |
| Severity / Priority | Minor / Low (the session is really ended, see SES-05; only stale information is shown) |
| Automation | SES-06 is kept with `enabled = false`; set it to `true` to reproduce |

## Data-driven tests (Phase 4)

Test cases that repeat the same steps with different data now run from one test method with a TestNG `@DataProvider` (data in `dataproviders/TestDataProvider.java`). Each data row starts with its test case ID, which appears in the TestNG report and in assertion messages. The cases above keep their IDs and expected results; only the automated method changed.

| Data provider | Automated method | Rows (test case IDs) |
|---|---|---|
| `categories` | `ProductTest.categoryShowsCorrectProducts` | HP-03a Phones, HP-03b Laptops, HP-03c Monitors |
| `signUpEmptyFields` | `SignUpTest.signUpWithEmptyFields` | REG-03 empty username, REG-04 empty password, **REG-05** both empty (new) |
| `loginEmptyFields` | `LoginTest.loginWithEmptyFields` | LOG-04a empty username, LOG-04b empty password, **LOG-04c** both empty (new) |
| `missingOrderFields` | `CheckoutTest.purchaseWithMissingRequiredFields` | ORD-04 empty name, ORD-05 empty card, ORD-06 both empty |

New cases added by the data-driven rows:

| ID | Title | Preconditions | Steps | Test data | Expected result | Priority | Type |
|---|---|---|---|---|---|---|---|
| REG-05 | Sign up with both fields empty | Home page opened | 1. Open Sign up<br>2. Leave both fields empty<br>3. Click Sign up | `""` / `""` | Alert `Please fill out Username and Password.` | Medium | Negative, EP |
| LOG-04c | Log in with both fields empty | Home page opened | 1. Open Log in<br>2. Leave both fields empty<br>3. Click Log in | `""` / `""` | Alert `Please fill out Username and Password.` | Medium | Negative, EP |

Suite total: 47 test runs per browser, 94 in Chrome + Edge (2 known-defect tests disabled).
