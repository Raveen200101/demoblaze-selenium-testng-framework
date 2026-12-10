# Test cases

Application under test: https://www.demoblaze.com/
Expected results are based on the live application, checked on 2026-12-10.

Common precondition for every test: a new browser session is started, maximized and opened on the DemoBlaze home page (`BaseTest.setUp`). The browser is closed after each test (`BaseTest.tearDown`).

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
