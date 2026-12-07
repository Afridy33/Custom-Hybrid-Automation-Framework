# Custom Hybrid Automation Framework

A hybrid (Page Object + data-driven + keyword-style helpers) test automation framework built from scratch in
**Java, Selenium 4, TestNG, Apache POI, Log4j2 and ExtentReports**, testing the
[TutorialsNinja OpenCart demo store](https://tutorialsninja.com/demo/).

**78 automated end-to-end tests across 4 modules** (94 executions per browser once the Excel data rows expand),
running on **Chrome, Firefox and Edge**, with the browser chosen through config files.

## Modules and coverage

| Module | Test classes | @Test methods | What is covered |
|---|---|---|---|
| 1. Login / Register | `TC001_AccountRegistrationTest`, `TC002_LoginTest`, `TC003_LoginDDT` | 19 | Registration happy path, newsletter, privacy-policy and duplicate-email warnings, field validation (Excel-driven), login/logout, wrong-password and unknown-email warnings, forgotten password, masked password, access control after logout, Excel-driven login matrix |
| 2. Search / Product | `TC004_SearchTest`, `TC005_ProductTest` | 23 | Search hits/misses/empty, case-insensitivity, partial match, description search, category filter, sort by name/price, list/grid view, Excel-driven search; product details, add to cart/compare/wish list, quantity, description tab, review validation |
| 3. Cart / Checkout | `TC006_ShoppingCartTest`, `TC007_CheckoutTest` | 17 | Empty cart, add/merge/remove items, quantity update and line-total maths, invalid coupon and gift voucher, header cart dropdown, out-of-stock flag, checkout redirect rules, guest/register options, guest-billing validation, returning-customer login on checkout |
| 4. Account / Wishlist | `TC008_MyAccountTest`, `TC009_WishListTest` | 19 | My Account sections, edit account, change password (mismatch, too short, success then re-login), newsletter, order history, address book, logout; wish list add/list/remove, header count, add to cart from wish list, add from search results |

## Framework structure

```
src/test/java
├── testBase/BaseClass.java          # driver factory (chrome/firefox/edge, headless), config, clean session per test, helpers
├── pageObjects/                     # 14 page classes (PageFactory + explicit waits in BasePage)
├── testCases/                       # TC001 ... TC009
└── utilities/
    ├── DataProviders.java           # one DataProvider per Excel sheet
    ├── XLUtility.java               # Apache POI read/write helpers
    └── ExtentReportManager.java     # TestNG listener: HTML report + screenshot on failure (thread-safe)
src/test/resources
├── config.properties                # URL, browser, headless, timeouts, test account, test products
└── log4j2.xml
testData/TestData.xlsx               # LoginTestData, RegistrationTestData, SearchTestData sheets
Master.xml        # all 4 modules, one browser (from config.properties)
CrossBrowser.xml  # all 4 modules on Chrome + Firefox + Edge in parallel
Smoke.xml         # tests tagged groups="smoke"
```

## Choosing the browser (config-driven)

Priority, highest first:

1. Command line: `mvn test -Dbrowser=firefox`
2. TestNG xml: `<parameter name="browser" value="edge"/>` (used by `CrossBrowser.xml`)
3. `config.properties`: `browser = chrome`

Headless: `headless = true` in `config.properties` or `-Dheadless=true`.
Drivers are resolved automatically by Selenium Manager - no driver downloads needed.

## Running

```bash
mvn test                                   # Master.xml on the browser in config.properties
mvn test -Dbrowser=edge                    # same suite on Edge
mvn test -DsuiteXmlFile=CrossBrowser.xml   # Chrome + Firefox + Edge in parallel
mvn test -DsuiteXmlFile=Smoke.xml          # smoke subset
```

Reports: `reports/Test-Report-<timestamp>.html` · Screenshots of failures: `screenshots/` · Logs: `logs/automation.log`

## Design notes

- **Clean state per test:** cookies are cleared and the home page reloaded before every test, so guest-cart tests never leak into each other.
- **No shared accounts for state-changing tests:** account and wish-list classes register a fresh account per class (per browser), so parallel cross-browser runs never edit the same customer. Wrong-password tests also use a throw-away account, because OpenCart locks an email after 5 failed logins.
- **Data-driven:** add a row to `TestData.xlsx` and a new test case runs, no code change. `RANDOM` in an email column generates a unique address.
- **Demo-site stock:** many products on the public demo are out of stock, and OpenCart then blocks checkout. Checkout-page tests detect this and **skip with a reason** instead of failing. Point `product.primary.id` at an in-stock product (or another OpenCart store) to run them end to end.
