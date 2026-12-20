# AI_REPORT – Use of AI Tools

## Tool
- **Claude (Anthropic) via Claude Code**: reviewing the old test, ideas for test cases, first drafts of code, and help with build warnings.

I used the AI's answers as a first draft. Before anything went into the project, I checked it against the site, read the code, and ran the tests.

## What I asked for and what I did with the answers

| # | What I asked | What I got | What I did with it |
|---|---|---|---|
| 1 | Review `OldTest` and list its problems | A list of issues: `Thread.sleep`, a long absolute XPath, a static driver, the empty `catch`, `assertTrue(true)`, comparing prices as strings | **Accepted after checking.** I checked each point against the code and ran the original test before writing it up in [CODE_REVIEW.md](task5-code-review/CODE_REVIEW.md) |
| 2 | Test case ideas for the login screen | A good list of positive and negative cases, plus "Forgot password" and "Remember me" cases | **Edited.** The site has no "Forgot password" or "Remember me" options, so I removed those cases. I copied the exact error messages from the site instead of using the AI's wording, which was close but not exact |
| 3 | A first version of the Page Objects | Working structure, but some locators were guessed CSS classes, and it used `getAttribute()` | **Fixed.** I checked the locators in DevTools and switched to the `data-test` attributes the site provides. `getAttribute()` is deprecated in Selenium 4, so I replaced it with `getDomAttribute()` |
| 4 | Unit test cases for `isSorted` | Empty list, one item, equal values, ascending and descending lists | **Accepted.** I added a case for `9.99` vs `15.99`, because that is the order that breaks a string comparison |
| 5 | How to get rid of the SLF4J warning at the start of each run | Add `slf4j-nop` as a dependency | **Accepted.** I added it with `test` scope only and checked that the warning was gone |

## Rejected AI suggestions

### Rejection 1: replace `Thread.sleep` with `implicitlyWait`
The AI suggested setting `driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10))` to fix the fixed sleeps in `OldTest`.

I didn't use it. An implicit wait applies to every element lookup in the session, so a check that an element is *not* on the page waits the full 10 seconds every time. The Selenium documentation also advises against mixing implicit and explicit waits. I used `WebDriverWait` with explicit conditions instead (page URL, page title, element visible).

### Rejection 2: compare the amounts as `double`
For Task 4, the AI's first version parsed the prices with `Double.parseDouble` and checked `assertEquals(total, itemTotal + tax, 0.01)`.

I didn't use it. `double` can't store values like `0.1` exactly, and a tolerance of 0.01 would let a one-cent mistake pass, which is exactly what this test should catch. I parse the amounts into `BigDecimal` and compare them with `compareTo`.

## How I checked the result
- I ran the full suite headless: 52 tests (40 unit, 12 UI) pass, and they also pass with a visible browser.
- To make sure the tests can actually fail, I temporarily changed an expected value in a UI test and in `isSorted`, saw the tests fail with a clear message, and then changed them back.
