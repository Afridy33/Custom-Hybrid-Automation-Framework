# Custom Hybrid Automation Framework

![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk)
![Selenium](https://img.shields.io/badge/Selenium-4.41-43B02A?logo=selenium)
![TestNG](https://img.shields.io/badge/TestNG-7.12-red)
![Maven](https://img.shields.io/badge/Maven-build-C71A36?logo=apachemaven)
![Browsers](https://img.shields.io/badge/browsers-Chrome%20%7C%20Firefox%20%7C%20Edge-blue)
![License](https://img.shields.io/badge/license-see%20LICENSE-lightgrey)

A **hybrid test automation framework built from scratch** in Java, combining the **Page Object Model**,
**data-driven testing** (Excel via Apache POI) and **config-driven cross-browser execution**.
It tests the end-to-end customer journeys of an e-commerce store, the
[TutorialsNinja OpenCart demo](https://tutorialsninja.com/demo/).

> **78 automated end-to-end tests across 4 modules** (94 executions per browser once the Excel data rows expand),
> running on **Chrome, Firefox and Edge** from a single config switch.

---

## Table of contents

- [Highlights](#highlights)
- [Tech stack](#tech-stack)
- [Architecture](#architecture)
- [Project structure](#project-structure)
- [Getting started](#getting-started)
- [Running the tests](#running-the-tests)
- [Configuration](#configuration)
- [Data-driven testing](#data-driven-testing)
- [Test coverage](#test-coverage)
- [Reports, logs and screenshots](#reports-logs-and-screenshots)
- [Design decisions](#design-decisions)
- [Known limitations](#known-limitations)
- [Adding a new test](#adding-a-new-test)

---

## Highlights

| | |
|---|---|
| **4 business modules** | Login / Register · Search / Product · Cart / Checkout · Account / Wishlist |
| **78 test methods** | Positive, negative and boundary scenarios, plus 3 Excel-driven tests (19 data rows) |
| **Cross-browser** | Chrome, Firefox and Edge, selected through `config.properties`, the TestNG XML or `-Dbrowser` |
| **Parallel runs** | `CrossBrowser.xml` runs all three browsers at the same time |
| **Data-driven** | Login, registration-validation and search data live in `testData/TestData.xlsx` |
| **Reporting** | ExtentReports HTML report with a screenshot attached to every failure |
| **Logging** | Log4j2 to the console and to `logs/automation.log` |
| **Test isolation** | Fresh session per test; state-changing tests use their own throw-away accounts |
| **Headless / CI-ready** | `-Dheadless=true` runs without opening a browser window |

## Tech stack

| Purpose | Tool |
|---|---|
| Language | Java 17+ |
| Browser automation | Selenium WebDriver 4 (Selenium Manager resolves drivers automatically) |
| Test runner | TestNG (groups, data providers, parallel suites, listeners) |
| Build | Maven + Surefire |
| Test data | Apache POI (`.xlsx`) |
| Reporting | ExtentReports 5 (Spark reporter) |
| Logging | Log4j2 |
| Test data generation | Apache Commons Lang (`RandomStringUtils`) |

## Architecture

```mermaid
flowchart LR
    subgraph Config["Configuration"]
        CP[config.properties]
        XML[TestNG suites<br/>Master / CrossBrowser / Smoke]
        XL[(TestData.xlsx)]
    end

    subgraph Framework
        BC[BaseClass<br/>driver factory, session reset,<br/>login/register helpers]
        DP[DataProviders + XLUtility]
        PO[Page Objects<br/>14 pages + BasePage waits]
        TC[Test classes<br/>TC001 to TC009]
        LS[ExtentReportManager<br/>listener]
    end

    subgraph Output
        RP[HTML report]
        SS[Failure screenshots]
        LG[Logs]
    end

    CP --> BC
    XML --> BC
    XML --> LS
    XL --> DP --> TC
    BC --> TC
    TC --> PO --> APP((OpenCart<br/>web app))
    LS --> RP
    LS --> SS
    BC --> LG
```

**How a test runs:** TestNG reads the suite XML → `BaseClass` loads `config.properties` and starts the browser →
before each test the cookies are cleared and the home page is opened → the test drives the app only through
page objects → assertions → the listener records the result and saves a screenshot on failure.

## Project structure

```
Custom-Hybrid-Automation-Framework
├── pom.xml                                # dependencies + Surefire (suite chosen with -DsuiteXmlFile)
├── Master.xml                             # all 4 modules on one browser (from config)
├── CrossBrowser.xml                       # all 4 modules on Chrome + Firefox + Edge in parallel
├── Smoke.xml                              # only tests in the "smoke" group
├── testData/
│   └── TestData.xlsx                      # LoginTestData · RegistrationTestData · SearchTestData
└── src/test
    ├── java
    │   ├── testBase/
    │   │   └── BaseClass.java             # browser factory, config, session reset, shared helpers
    │   ├── pageObjects/                   # Page Object Model (PageFactory + explicit waits)
    │   │   ├── BasePage.java              # click/type/wait helpers shared by all pages
    │   │   ├── HomePage.java              # header: search, cart, wish list, account menu
    │   │   ├── LoginPage.java  ·  AccountRegistrationPage.java  ·  ForgottenPasswordPage.java
    │   │   ├── SearchResultsPage.java  ·  ProductPage.java
    │   │   ├── ShoppingCartPage.java  ·  CheckoutPage.java
    │   │   └── MyAccount.java  ·  EditAccountPage.java  ·  ChangePasswordPage.java
    │   │       NewsletterPage.java  ·  WishListPage.java
    │   ├── testCases/
    │   │   ├── TC001_AccountRegistrationTest.java   ┐
    │   │   ├── TC002_LoginTest.java                 ├ Module 1
    │   │   ├── TC003_LoginDDT.java                  ┘
    │   │   ├── TC004_SearchTest.java                ┐ Module 2
    │   │   ├── TC005_ProductTest.java               ┘
    │   │   ├── TC006_ShoppingCartTest.java          ┐ Module 3
    │   │   ├── TC007_CheckoutTest.java              ┘
    │   │   ├── TC008_MyAccountTest.java             ┐ Module 4
    │   │   └── TC009_WishListTest.java              ┘
    │   └── utilities/
    │       ├── DataProviders.java         # one @DataProvider per Excel sheet
    │       ├── XLUtility.java             # Apache POI read/write helpers
    │       └── ExtentReportManager.java   # TestNG listener: report + screenshots (thread-safe)
    └── resources
        ├── config.properties              # URL, browser, headless, timeouts, account, products
        └── log4j2.xml
```

## Getting started

### Prerequisites

- **JDK 17 or newer** (`java -version`)
- **Maven 3.8+** (`mvn -version`), or IntelliJ IDEA, which has Maven built in
- At least one of **Chrome, Firefox or Edge** installed

There is no need to download ChromeDriver, GeckoDriver or EdgeDriver: Selenium Manager fetches the matching driver on the first run.

### Clone and build

```bash
git clone https://github.com/Afridy33/Custom-Hybrid-Automation-Framework.git
cd Custom-Hybrid-Automation-Framework
git checkout master
mvn clean test-compile
```

## Running the tests

| Goal | Command |
|---|---|
| Full regression on the browser set in `config.properties` | `mvn test` |
| Same suite on another browser | `mvn test -Dbrowser=firefox` |
| All modules on Chrome, Firefox and Edge in parallel | `mvn test -DsuiteXmlFile=CrossBrowser.xml` |
| Smoke tests only | `mvn test -DsuiteXmlFile=Smoke.xml` |
| Without opening a browser window (CI) | `mvn test -Dheadless=true` |
| One test class | `mvn test -Dtest=TC006_ShoppingCartTest` |

From IntelliJ: right-click `Master.xml`, `CrossBrowser.xml` or `Smoke.xml` and choose **Run**.

## Configuration

Everything environment-specific lives in `src/test/resources/config.properties`:

```properties
appURL   = https://tutorialsninja.com/demo/
browser  = chrome          # chrome | firefox | edge
headless = false
implicitWait = 5
explicitWait = 10
email    = <registered test account>
password = <its password>
product.primary.id   = 40  # product used by cart / wishlist / checkout tests
product.secondary.id = 43
testDataFile = testData/TestData.xlsx
```

**Which browser runs?** The first value found wins:

1. `-Dbrowser=...` on the command line
2. `<parameter name="browser" value="..."/>` in the TestNG XML (this is how `CrossBrowser.xml` sets one browser per `<test>`)
3. `browser=` in `config.properties`

## Data-driven testing

Three tests read their inputs from `testData/TestData.xlsx`. Each sheet feeds one TestNG `@DataProvider`, and every row becomes a separate test execution.

| Sheet | Columns | Used by | Rows |
|---|---|---|---|
| `LoginTestData` | email, password, Valid/Invalid | `TC003_LoginDDT.verify_loginDDT` | 5 |
| `RegistrationTestData` | scenario, first/last name, email, phone, password, confirm, error field, expected error | `TC001.verify_registration_field_validation_DDT` | 8 |
| `SearchTestData` | search term, expected product | `TC004.verify_search_DDT` | 6 |

To add a scenario, add a row in Excel; no code change is needed. In the email column, `RANDOM` generates a unique address at runtime.

## Test coverage

| Module | Classes | Test methods | Executions per browser |
|---|---|---|---|
| 1. Login / Register | TC001, TC002, TC003 | 19 | 30 |
| 2. Search / Product | TC004, TC005 | 23 | 28 |
| 3. Cart / Checkout | TC006, TC007 | 17 | 17 |
| 4. Account / Wishlist | TC008, TC009 | 19 | 19 |
| **Total** | **9 classes** | **78** | **94**, or **282** across 3 browsers |

Tests are also tagged with TestNG groups (`smoke`, `regression`, `ddt`, and one group per area such as `cart` or `wishlist`), so any slice can be run on its own.

<details>
<summary><b>Module 1: Login / Register (19)</b></summary>

**TC001_AccountRegistrationTest**
- Register a new account successfully
- Register with newsletter subscription
- Registration without accepting the Privacy Policy shows a warning
- Submitting an empty form shows every field error
- Registering an already-used email shows a warning
- New customer is logged in straight after registering
- "login page" link on the registration page
- Field validation, data-driven (8 Excel rows: name length, phone, password length, confirm mismatch)

**TC002_LoginTest**
- Login with valid credentials
- Wrong password shows a warning
- Unregistered email shows a warning
- Empty credentials show a warning
- Password field is masked
- Forgotten Password page opens
- Forgotten Password with an unknown email shows a warning
- "New Customer → Continue" opens registration
- Logout
- My Account redirects to login after logout

**TC003_LoginDDT**
- Login matrix, data-driven (5 Excel rows of valid and invalid credentials)
</details>

<details>
<summary><b>Module 2: Search / Product (23)</b></summary>

**TC004_SearchTest**
- Valid term returns only matching products
- Non-existent product shows "no results"
- Empty search shows "no results"
- Search is case-insensitive
- Partial name matches
- "Search in product descriptions" widens the results
- Category filter narrows the results
- Sort by Name (A–Z)
- Sort by Name (Z–A)
- Sort by Price (Low > High)
- List / grid view toggle
- Search, data-driven (6 Excel rows of term → expected product)

**TC005_ProductTest**
- Product page shows name, price and availability
- Product opens from search results
- Featured product on the home page opens its product page
- Add to cart shows a success message
- Quantity 3 updates the header cart
- Description tab shows content
- Review without a rating shows a warning
- Review with too-short text shows a warning
- Review with too-short name shows a warning
- Add to compare shows a success message
- Add to wish list as a guest asks to log in
</details>

<details>
<summary><b>Module 3: Cart / Checkout (17)</b></summary>

**TC006_ShoppingCartTest**
- Empty cart shows the empty message
- Added product is listed in the cart
- Two different products are listed
- Adding the same product twice merges into one row with quantity 2
- Updating the quantity recalculates the row total (unit price × quantity)
- Removing the product empties the cart
- Invalid coupon shows a warning
- Invalid gift voucher shows a warning
- Header cart dropdown lists the added product
- "Continue Shopping" returns home
- Out-of-stock product is flagged with ***

**TC007_CheckoutTest**
- Checkout with an empty cart redirects to the cart
- Header "Checkout" link with an empty cart redirects to the cart
- Cart "Checkout" leads to checkout, or to the stock warning when the item is unavailable
- Checkout page offers Guest and Register options
- Guest checkout mandatory-field validation
- Returning-customer login with bad credentials on checkout shows a warning
</details>

<details>
<summary><b>Module 4: Account / Wishlist (19)</b></summary>

**TC008_MyAccountTest**
- My Account shows all sections
- Edit account updates the first name
- Edit account with an empty first name shows an error
- Change password with a mismatched confirmation shows an error
- Change password that is too short shows an error
- Change password, then log in with the new password
- Newsletter subscribe is saved
- Order history is empty for a new account
- Address book page opens
- Logout from My Account

**TC009_WishListTest**
- Wish list is empty for a new account
- Add to wish list from the product page shows a success message
- Added product is listed in the wish list
- Header wish list count updates
- Remove a product from the wish list
- Add to cart from the wish list
- Add to wish list from search results
- Two products in the wish list
- Wish list opens from My Account
</details>

## Reports, logs and screenshots

| Output | Location |
|---|---|
| ExtentReports HTML report (pass/fail/skip, browser, groups, data-row parameters) | `reports/Test-Report-<timestamp>.html` |
| Screenshot of the page at the moment a test failed (also embedded in the report) | `screenshots/` |
| Execution log | `logs/automation.log` |
| TestNG's own reports | `target/surefire-reports/` |

All of these folders are git-ignored.

## Design decisions

- **Page Object Model with a shared `BasePage`.** Locators live only in page classes. `BasePage` wraps every click and type in an explicit wait, with a JavaScript-click fallback for elements covered by sticky headers (mostly Firefox).
- **Clean state for every test.** `BaseClass.resetSession()` clears cookies and reloads the home page before each test, so guest-cart and login tests never leak into each other and can run in any order.
- **No shared accounts for state-changing tests.** Account and wish-list classes register a **fresh account per class, per browser**, so the three parallel browsers never edit the same customer. The wrong-password test also uses a throw-away account, because OpenCart locks an email after 5 failed logins.
- **Thread-safe reporting.** The Extent listener keeps one report node per thread (`ThreadLocal`), so parallel cross-browser runs don't mix results.
- **Assertions on real business rules,** not only on page loads: row total = unit price × quantity, sort order, merged cart rows, the exact validation messages.
- **Portable.** Paths use `File.separator`, the browser and data file come from config, and drivers are resolved by Selenium Manager, so it runs on Windows, macOS and Linux.

## Known limitations

- **Demo-site stock.** Many products on the public TutorialsNinja demo are out of stock, and OpenCart then blocks checkout. The checkout-page tests detect this and **skip with a reason** instead of failing. Point `product.primary.id` at an in-stock product, or at your own OpenCart instance, to run them end to end.
- **Live public site.** The demo is shared and can be slow or change its data. Occasional timeouts are environmental, not framework failures; rerun or point `appURL` at a local OpenCart instance.
- **No order placement.** Tests stop before "Confirm Order" so that the shared demo isn't polluted with orders.

## Adding a new test

1. **Page:** add locators and actions to the relevant class in `pageObjects/`, or create a new class that `extends BasePage`.
2. **Test:** create a class in `testCases/` that `extends BaseClass` and add `@Test(groups = {"<module>", "regression"})` methods.
3. **Data (optional):** add a sheet to `TestData.xlsx` and a matching `@DataProvider` in `DataProviders.java`.
4. **Suite:** add the class to `Master.xml` (and to each `<test>` in `CrossBrowser.xml`).

---

**Author:** Syed Afridy Hussain · [GitHub @Afridy33](https://github.com/Afridy33)
