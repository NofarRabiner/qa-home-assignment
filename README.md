# SauceDemo – QA Automation Home Assignment

Automation for https://www.saucedemo.com in **Java 17 + Selenium 4 + TestNG**, using the Page Object pattern.

The project has **one folder per task**. The code the tasks share (driver, config, Page Objects, `BaseTest`) is in `framework`.

## Tasks

| Task | Folder | Main files |
|---|---|---|
| 1 – STD document for the login screen | [task1-std](task1-std) | [STD_Login.md](task1-std/STD_Login.md), [STD_Login.docx](task1-std/STD_Login.docx) |
| 2 – Framework and login (BeforeMethod/AfterMethod, `-Dheadless=true`) | [task2-login](task2-login) | [LoginTest](task2-login/src/test/java/com/saucedemo/login/LoginTest.java), [BaseTest](framework/src/main/java/com/saucedemo/base/BaseTest.java) |
| 3 – Sorting (`lohi`, `hilo`) + sort-check method + unit tests without a browser | [task3-sorting](task3-sorting) | [PriceSortChecker](task3-sorting/src/main/java/com/saucedemo/sorting/PriceSortChecker.java), [SortTest](task3-sorting/src/test/java/com/saucedemo/sorting/SortTest.java), [PriceSortCheckerTest](task3-sorting/src/test/java/com/saucedemo/sorting/PriceSortCheckerTest.java) |
| 4 – End-to-end purchase of the cheapest product | [task4-e2e-purchase](task4-e2e-purchase) | [PurchaseE2ETest](task4-e2e-purchase/src/test/java/com/saucedemo/purchase/PurchaseE2ETest.java) |
| 5 – Code review and fix (12 issues, all fixed) | [task5-code-review](task5-code-review) | [CODE_REVIEW.md](task5-code-review/CODE_REVIEW.md), [ReviewedTest](task5-code-review/src/test/java/com/saucedemo/review/ReviewedTest.java), [OldTest.java.txt](task5-code-review/OldTest.java.txt) |
| AI usage | (root) | [AI_REPORT.md](AI_REPORT.md) |

Each task folder has a short README with its files and the command to run it.

**Latest run:** 52 tests (40 unit, 12 UI): `Failures: 0, Errors: 0, Skipped: 0`, in headless Chrome.

## Requirements
- JDK 17 or later
- Chrome (or Edge/Firefox with `-Dbrowser=...`)
- You do **not** need to install Maven: the project includes the Maven Wrapper (`mvnw`). You do **not** need to download chromedriver: Selenium Manager downloads the matching driver automatically.

## Running

Windows: `mvnw.cmd`. Linux/macOS: `./mvnw`. Run the commands from the project root.

```bash
# All tasks (unit + UI), visible browser
./mvnw test

# All tasks, headless
./mvnw test -Dheadless=true

# Unit tests only, no browser
./mvnw test -DexcludedGroups=ui

# One task (-am also builds the framework module it depends on)
./mvnw test -pl task4-e2e-purchase -am -Dheadless=true

# One test class, in a different browser
./mvnw test -pl task5-code-review -am -Dtest=ReviewedTest -Dbrowser=edge
```

| Parameter | Default | Description |
|---|---|---|
| `headless` | `false` | Run without a browser window |
| `browser` | `chrome` | `chrome` / `edge` / `firefox` |
| `baseUrl` | `https://www.saucedemo.com` | Environment URL |
| `timeoutSeconds` | `10` | Maximum time for explicit waits |
| `excludedGroups` / `groups` | – | UI tests are in the TestNG group `ui`; `-DexcludedGroups=ui` runs only the unit tests |

**Reports:** `<module>/target/surefire-reports/index.html` (TestNG report). **On failure**, a screenshot is saved to `<module>/target/screenshots/`.

## Project structure

```
pom.xml                 parent POM: versions, Surefire settings (parallel methods, 3 threads)
framework/              shared code, used by tasks 2–5
  src/main/java/com/saucedemo/
    config/   Config (run parameters), TestUser (test users)
    driver/   DriverFactory (Chrome/Edge/Firefox, headless)
    pages/    Page Objects: Login, Inventory, Cart, CheckoutInformation, CheckoutOverview, CheckoutComplete
    model/    Product, SortOption
    utils/    PriceUtils (parseAmount)
    base/     BaseTest: a new browser per test (@BeforeMethod), quit and screenshot on failure (@AfterMethod)
  src/test/   unit tests for PriceUtils
task1-std/              STD_Login.md, STD_Login.docx
task2-login/            LoginTest
task3-sorting/          PriceSortChecker + SortOrder (main), SortTest + PriceSortCheckerTest (test)
task4-e2e-purchase/     PurchaseE2ETest
task5-code-review/      OldTest.java.txt, CODE_REVIEW.md, ReviewedTest
AI_REPORT.md
```

## Key decisions
- **Multi-module Maven build, one module per task.** Each answer can be read and run on its own, while the framework code exists only once. Task 5 depends on task 3, because the fixed test reuses the sort check.
- **A separate browser per test** (`@BeforeMethod`/`@AfterMethod(alwaysRun = true)`): full isolation, with no cart or session carried over between tests. The driver is held in a `ThreadLocal`, so the UI tests run in parallel (`parallel=methods`, 3 threads) without interfering with each other.
- **Explicit waits only.** No `Thread.sleep` and no implicit wait. Each Page Object waits for its own URL and title before it is returned.
- **Locators:** `id` and `data-test`. The site exposes these specifically for testing, and they don't depend on styling or DOM structure.
- **Money = `BigDecimal`**, parsed from the text and compared with `compareTo`. No `double` and no string comparison.
- **The sort-check method (`isSorted`)** is simple: one pass over adjacent pairs, without sorting a copy. It is non-strict: equal values are allowed (the site has two products at `$15.99`).
- **Tests that can fail:** `SortTest` has a precondition that checks the list is **not** already sorted before selecting the option (otherwise the test proves nothing). It also checks that sorting did not add, remove or change any products.

## Assumptions (Task 4)
- The cheapest product is chosen from the prices read from the page (`min` over the list). If several products share the lowest price, the first one in display order is chosen.
- The test also checks that Item total equals the chosen product's price, and that the cart and the overview page contain exactly that product.
- The tax rate is not verified, because the requirement doesn't define it. The test verifies that `Total == Item total + Tax` exactly, to the cent.
- The customer details at checkout (name and postal code) are dummy values.
