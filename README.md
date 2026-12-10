# DemoBlaze E-Commerce End-to-End Automation Testing Framework

UI end-to-end test automation for [DemoBlaze](https://www.demoblaze.com/) using **Java, Selenium WebDriver, TestNG and Maven**, built with the **Page Object Model (POM)** design pattern.

> Work in progress. This README is completed in the final documentation phase.

## Tech stack

| Tool | Version | Purpose |
|---|---|---|
| Java | 25 | Language |
| Maven | 3.9+ | Build and dependency management |
| Selenium WebDriver | 4.54.0 | Browser automation (Selenium Manager handles drivers) |
| TestNG | 7.12.0 | Test framework, assertions, suites, reports |
| Maven Surefire | 3.5.6 | Runs the `testng.xml` suite on `mvn test` |

## Project structure

```
E2E_Testing/
├── pom.xml                         dependencies and Surefire plugin
├── testng.xml                      TestNG suite
├── docs/                           analysis, test plan, test cases
├── .github/workflows/              GitHub Actions CI (planned)
└── src/test/
    ├── java/org/example/
    │   ├── base/                   BaseTest: browser setup and teardown
    │   ├── pages/                  Page objects (locators + page actions)
    │   ├── tests/                  Test classes (scenarios + assertions)
    │   ├── config/                 ConfigReader for config.properties
    │   ├── utils/                  Shared helpers (planned)
    │   ├── listeners/              TestNG listener, failure screenshots (planned)
    │   └── dataproviders/          TestNG DataProviders (planned)
    └── resources/
        ├── config.properties       base URL, browser, headless, wait time
        └── test-data/              test data files (planned)
```

## Running the tests

```bash
mvn clean test                      # Chrome, visible window
mvn clean test -Dheadless=true      # Chrome, headless
mvn clean test -Dbrowser=firefox    # Firefox
```

Or right-click `testng.xml` in IntelliJ IDEA and choose **Run**.

Reports: `target/surefire-reports/index.html` and `emailable-report.html`.

## Roadmap

- [x] Framework foundation (Maven, TestNG, BaseTest, first page object, smoke tests)
- [ ] Product browsing and product details
- [ ] Sign up and login
- [ ] Cart
- [ ] Checkout and order placement
- [ ] Session and logout behaviour
- [ ] DataProviders, listener with failure screenshots, Chrome + Firefox
- [ ] GitHub Actions CI
- [ ] Test plan and test case documentation
