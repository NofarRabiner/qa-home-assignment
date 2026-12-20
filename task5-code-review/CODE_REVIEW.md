# Task 5 – Code Review: `OldTest`

Original code: [OldTest.java.txt](OldTest.java.txt) · Fixed code: [ReviewedTest.java](src/test/java/com/saucedemo/review/ReviewedTest.java)

## Bottom line

**`OldTest` is a "false green": it always passes, whatever state the site is in.** This is not just a matter of style. Even if sorting on the site is completely broken, even if login fails, and even if an exception is thrown, TestNG reports PASS. A test like this is worse than no test at all, because it gives false confidence.

Three separate issues guarantee this, and each one is enough on its own: `assertTrue(true)` (#7), the `catch` that swallows everything (#8), and the `if` that only prints (#7). On top of that, the logic itself is wrong twice (#4, #6).

## Checked by running it

I didn't want to rely on theory (or on AI) for what actually happens, so I ran the `OldTest` steps once as they are (headless) and printed the values:

| What was checked | Actual result |
|---|---|
| Prices before sorting | `[$29.99, $9.99, $15.99, $49.99, $7.99, $15.99]` |
| `prices.get(0)` / `prices.get(last)` **after** choosing `lohi`, from the list read before sorting | `first=$29.99`, `last=$15.99`. No `StaleElementReferenceException`: React reuses the same DOM nodes and only moves them, so the old references are still valid but hold the **old order** |
| Prices after sorting (read again) | `[$7.99, $9.99, $15.99, $15.99, $29.99, $49.99]`: the site sorts correctly |
| `"$7.99".compareTo("$49.99")` | `3` (positive). String comparison decides that 7.99 is "greater" than 49.99 |

Conclusion: even if the code read the prices after sorting, the string comparison would decide the list is **not** sorted. In practice `"sorted"` is never printed, and the test still passes.

## Issues

| # | Severity | Issue | Impact | Fix in `ReviewedTest` |
|---|---|---|---|---|
| 1 | Critical | `static WebDriver driver = new ChromeDriver()`: the driver is created when the class loads, there is no `@BeforeMethod`/`@AfterMethod`, and no `quit()` | The browser and the chromedriver process stay open after every run (resource leak). State is shared between tests, so there is no isolation. Not safe to run in parallel. No way to run headless or in another browser. If creating the driver fails, the whole class fails with `ExceptionInInitializerError` | ✅ A new driver per test via `BaseTest` (`ThreadLocal`, `quit()` in `@AfterMethod(alwaysRun = true)`) |
| 2 | High | Absolute XPath `/html/body/div/div/div[2]/...` for the username field | Breaks on any small change to the page structure, and is hard to read. The field has a stable `id="user-name"` | ✅ `By.id("user-name")` inside `LoginPage` |
| 3 | High | `Thread.sleep(5000)` | Wastes 5 seconds on every run even when the page is ready after 300 ms, and still doesn't guarantee the page has loaded (slow server = random failure) | ✅ Explicit waits (`WebDriverWait`) for the URL, the title and the products |
| 4 | Critical | The price list is read **before** the sort option is chosen | The test checks the initial order, not the result of sorting (shown above) | ✅ Prices are read after `sortBy(...)`, and `sortBy` waits until the selection is applied |
| 5 | High | Only the first and last prices are compared | A list like `1, 9, 2, 10` "passes". This is not a sort check | ✅ `PriceSortChecker.isSorted` (Task 3) checks every adjacent pair |
| 6 | Critical | Prices compared as strings (`String.compareTo`) | Lexicographic comparison: `"$7.99" > "$49.99"` and `"$9.99" > "$15.99"`. The result is wrong even when the site works | ✅ Parsed to `BigDecimal` (`PriceUtils.parseAmount`) and compared numerically |
| 7 | Critical | No real assertion: `if (...) println("sorted")` followed by `Assert.assertTrue(true)` | The test can never fail | ✅ `assertTrue(isSorted(...), "<message with the actual prices>")`, plus a check that the selected value is `lohi` |
| 8 | Critical | `catch (Exception e) { println("error"); }` | Every exception (element not found, timeout, even an `AssertionError` if there were one) is swallowed, and the test is marked as passed. The stack trace is lost too | ✅ No try/catch. An exception fails the test with the full stack trace, and a screenshot is saved |
| 9 | Low | Name `test1`, no `description` | The report doesn't say what failed | ✅ `productsAreSortedByPriceLowToHigh` + `description` |
| 10 | Medium | No check that login succeeded | If login fails, `findElements` quietly returns an empty list, and then `findElement` for the sort dropdown throws `NoSuchElementException`. The exception is swallowed by the catch (#8), and the test "passes" without anyone knowing that login failed | ✅ `loginAs` waits for the products page. There is also an assertion that there is more than one product |
| 11 | Low | URL, username and password hard-coded in the test | Changing the environment means changing code in every test | ✅ `Config.baseUrl()` (can be overridden with `-DbaseUrl`), `TestUser` |
| 12 | Low | `System.out.println` instead of reporting, `import org.openqa.selenium.*`, unnecessary `throws Exception` | Noise, and output that doesn't reach the report | ✅ Detailed assertion messages instead of prints, explicit imports |

## What I checked after the fix

- `ReviewedTest` passes against the site (headless and headed), as part of a suite of 52 tests.
- **The fixed test can fail**: I temporarily reversed the expected sort direction in `SortTest` and got a failure with a clear message and a screenshot:
  `Prices are not sorted DESCENDING after choosing 'Price (low to high)': [7.99, 9.99, 15.99, 15.99, 29.99, 49.99]`
- `isSorted` itself has unit tests, including the case "first and last in order but the middle isn't" (issue #5) and the case `9.99 < 15.99` (issue #6). I ran broken versions of the method (mutation testing), for example comparing only the first and last, and the tests caught every one of them.
