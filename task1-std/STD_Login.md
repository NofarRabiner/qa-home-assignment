# STD – Software Test Description
## Login Screen – SauceDemo

| Field | Value |
|---|---|
| System | SauceDemo (Swag Labs), https://www.saucedemo.com |
| Component | Login screen (`/`) |
| Document version | 1.0 |
| Date | 20/12/2026 |
| Status | Ready for review |

---

## 1. Purpose
This document defines the test cases for the login screen: what is tested, with which data, how it is run and what the expected result is. The goal is to make sure that only authorized users get into the system, that unauthorized or locked users are rejected with a clear message, and that the screen is usable, accessible and secure at a basic level.

## 2. Scope
**In scope:** credential validation (username/password), error messages, empty-field validation, locked user, protection of internal pages from access without login, logout and session, basic UI, keyboard accessibility, basic security (malicious input), browser and screen compatibility.

**Out of scope:** functionality after login (products, cart, checkout), load testing, full penetration testing. The screen has no "Forgot password", "Remember me" or sign-up features, so they are not tested.

## 3. References
- There is no formal requirements document for the site. The requirements in section 5 were **derived** from the site's behavior, the text shown on the screen (list of users and password) and common practice for login screens. Any requirement that is not certain is marked as an open question (section 7).

## 4. Test environment
| Item | Value |
|---|---|
| Environment | Public production: https://www.saucedemo.com |
| Browsers | Chrome (primary), Edge, Firefox, Safari (compatibility check) |
| Resolutions | Desktop 1920×1080, Tablet 768×1024, Mobile 375×812 |
| Automation tools | Java 17, Selenium 4, TestNG (this project) |

## 5. Requirements (derived)
| ID | Requirement |
|---|---|
| REQ-01 | An existing, unlocked user with the correct password is taken to the products page (`/inventory.html`) |
| REQ-02 | Wrong credentials (unknown user or wrong password) are rejected with one generic message that doesn't reveal which field is wrong |
| REQ-03 | A locked user (`locked_out_user`) is rejected with a specific message, even with the correct password |
| REQ-04 | Required fields: an empty username or an empty password is rejected with a specific message for each field |
| REQ-05 | The error message can be dismissed, and the red marking on the fields is removed with it |
| REQ-06 | Internal pages can't be accessed without logging in. Direct access returns to the login screen with a message |
| REQ-07 | The password is hidden while typing |
| REQ-08 | Malicious or unusual input doesn't cause a system error, isn't executed as code and doesn't bypass authentication |
| REQ-09 | The screen can be used with the keyboard only and displays correctly in the supported browsers and resolutions |

## 6. Test data
| ID | Username | Password | Note |
|---|---|---|---|
| D-01 | `standard_user` | `secret_sauce` | Valid user |
| D-02 | `locked_out_user` | `secret_sauce` | Locked user |
| D-03 | `standard_user` | `wrong_password` | Wrong password |
| D-04 | `no_such_user` | `secret_sauce` | Unknown user |
| D-05 | `problem_user`, `performance_glitch_user`, `error_user`, `visual_user` | `secret_sauce` | Special users listed on the screen |
| D-06 | `' OR '1'='1` | `' OR '1'='1` | SQL injection |
| D-07 | `<script>alert(1)</script>` | `x` | XSS |
| D-08 | A 1,000-character string | A 1,000-character string | Long input |

**Expected messages** (exact text, verified against the site):
- `M-01`: `Epic sadface: Username and password do not match any user in this service`
- `M-02`: `Epic sadface: Sorry, this user has been locked out.`
- `M-03`: `Epic sadface: Username is required`
- `M-04`: `Epic sadface: Password is required`
- `M-05`: `Epic sadface: You can only access '/inventory.html' when you are logged in.`

## 7. Assumptions and open questions
| # | Topic | Assumption in the test cases | Question for the PO |
|---|---|---|---|
| A-1 | Case sensitivity of the username | The username is case-sensitive (`Standard_User` is rejected) | Is this the intended behavior? |
| A-2 | Spaces at the start or end of the username | No trim, so `" standard_user "` is rejected | Should the username be trimmed? |
| A-3 | Repeated failed attempts | No lockout after X attempts (no requirement) | **Security risk**: is rate limiting or a temporary lockout required? |
| A-4 | Login time | Login completes within 3 seconds | What is the SLA? (`performance_glitch_user` is slow on purpose) |

## 8. Test cases

**Priority:** P1 = blocker or critical, P2 = important, P3 = nice to have. **Automation:** ✅ implemented in `LoginTest`, 🔜 candidate for automation, ✋ manual.

### 8.1 Summary

| ID | Test case | Requirement | Priority | Type | Automation |
|---|---|---|---|---|---|
| TC-LOGIN-001 | Valid login | REQ-01 | P1 | Positive | ✅ `validLoginOpensInventoryPage` |
| TC-LOGIN-002 | Wrong password | REQ-02 | P1 | Negative | ✅ `wrongPasswordIsRejected` |
| TC-LOGIN-003 | Unknown user | REQ-02 | P1 | Negative | ✅ `invalidCredentialsShowExpectedError` |
| TC-LOGIN-004 | Username in different case | REQ-02, A-1 | P2 | Negative | 🔜 |
| TC-LOGIN-005 | Locked user | REQ-03 | P1 | Negative | ✅ `lockedOutUserIsBlocked` |
| TC-LOGIN-006 | Empty username | REQ-04 | P1 | Validation | ✅ `invalidCredentialsShowExpectedError` |
| TC-LOGIN-007 | Empty password | REQ-04 | P1 | Validation | ✅ `invalidCredentialsShowExpectedError` |
| TC-LOGIN-008 | Both fields empty | REQ-04 | P2 | Validation | ✅ `invalidCredentialsShowExpectedError` |
| TC-LOGIN-009 | Password is case-sensitive | REQ-02 | P2 | Negative | ✅ `invalidCredentialsShowExpectedError` |
| TC-LOGIN-010 | Spaces around the username | REQ-02, A-2 | P3 | Boundary | 🔜 |
| TC-LOGIN-011 | Dismiss the error message | REQ-05 | P2 | UI | 🔜 |
| TC-LOGIN-012 | Valid login after a failed attempt | REQ-01 | P2 | Positive | 🔜 |
| TC-LOGIN-013 | Submit with the Enter key | REQ-09 | P2 | Usability | 🔜 |
| TC-LOGIN-014 | Password is hidden | REQ-07 | P1 | Security/UI | 🔜 |
| TC-LOGIN-015 | Direct access to an internal page without login | REQ-06 | P1 | Security | 🔜 |
| TC-LOGIN-016 | Logout and browser Back | REQ-06 | P1 | Security | 🔜 |
| TC-LOGIN-017 | Session survives a page refresh | REQ-01 | P2 | Functional | 🔜 |
| TC-LOGIN-018 | SQL injection | REQ-08 | P1 | Security | 🔜 |
| TC-LOGIN-019 | XSS in the username field | REQ-08 | P1 | Security | 🔜 |
| TC-LOGIN-020 | Very long input | REQ-08 | P3 | Boundary | 🔜 |
| TC-LOGIN-021 | Special users can log in | REQ-01 | P2 | Positive | 🔜 |
| TC-LOGIN-022 | Login time | A-4 | P3 | Performance | 🔜 |
| TC-LOGIN-023 | Screen elements and texts | REQ-09 | P2 | UI | 🔜 |
| TC-LOGIN-024 | Keyboard navigation and accessibility | REQ-09 | P2 | Accessibility | ✋ partial |
| TC-LOGIN-025 | Browser and resolution compatibility | REQ-09 | P2 | Compatibility | ✋ / 🔜 (`-Dbrowser`) |
| TC-LOGIN-026 | Repeated failed attempts | A-3 | P2 | Security | ✋ |

### 8.2 Details

**Common precondition for all test cases:** a clean browser (no cookies), open at https://www.saucedemo.com.

---

#### TC-LOGIN-001: Valid login
- **Data:** D-01
- **Steps:** 1. Enter `standard_user` in the Username field. 2. Enter `secret_sauce` in the Password field. 3. Click Login.
- **Expected result:** Navigates to `/inventory.html`, the `Products` title is shown and the list has products. No error message.

#### TC-LOGIN-002: Wrong password
- **Data:** D-03
- **Steps:** Enter `standard_user` and `wrong_password` and click Login.
- **Expected result:** Message M-01, stays on the login screen, the fields are marked in red with an X icon. The message is the same as for an unknown user (doesn't reveal whether the user exists).

#### TC-LOGIN-003: Unknown user
- **Data:** D-04
- **Steps:** Enter `no_such_user` and `secret_sauce` and click Login.
- **Expected result:** Message M-01, stays on the login screen.

#### TC-LOGIN-004: Username in different case
- **Steps:** Enter `Standard_User` and `secret_sauce` and click Login.
- **Expected result (per A-1):** Message M-01, no login.

#### TC-LOGIN-005: Locked user
- **Data:** D-02
- **Steps:** Enter `locked_out_user` and `secret_sauce` and click Login.
- **Expected result:** Message M-02, no login, stays on the login screen.

#### TC-LOGIN-006: Empty username
- **Steps:** Leave Username empty, enter `secret_sauce` and click Login.
- **Expected result:** Message M-03, no login.

#### TC-LOGIN-007: Empty password
- **Steps:** Enter `standard_user`, leave Password empty and click Login.
- **Expected result:** Message M-04, no login.

#### TC-LOGIN-008: Both fields empty
- **Steps:** Click Login without entering anything.
- **Expected result:** Message M-03 (the username is checked first), no login.

#### TC-LOGIN-009: Password is case-sensitive
- **Steps:** Enter `standard_user` and `SECRET_SAUCE` and click Login.
- **Expected result:** Message M-01, no login.

#### TC-LOGIN-010: Spaces around the username
- **Steps:** Enter `" standard_user "` (a space before and after) and `secret_sauce` and click Login.
- **Expected result (per A-2):** Message M-01. If it is decided to trim the username, the expected result changes to a successful login.

#### TC-LOGIN-011: Dismiss the error message
- **Steps:** 1. Click Login with empty fields. 2. Check that an error is shown. 3. Click the X button on the message.
- **Expected result:** The message disappears, the X icons in the fields disappear and the red border is removed. The screen returns to its initial state and allows another attempt.

#### TC-LOGIN-012: Valid login after a failed attempt
- **Steps:** 1. Run TC-LOGIN-002. 2. Correct the password to `secret_sauce` and click Login.
- **Expected result:** Successful login, as in TC-LOGIN-001. The previous error doesn't "stick".

#### TC-LOGIN-013: Submit with the Enter key
- **Steps:** Enter valid credentials and press Enter while the cursor is in the Password field.
- **Expected result:** Successful login, without clicking the button.

#### TC-LOGIN-014: Password is hidden
- **Steps:** Type a password in the Password field.
- **Expected result:** The characters are shown as dots (the field is `type="password"`), and the password doesn't appear in the URL after submitting.

#### TC-LOGIN-015: Direct access to an internal page without login
- **Steps:** In a clean browser, go directly to `https://www.saucedemo.com/inventory.html`. Repeat for `/cart.html` and `/checkout-step-one.html`.
- **Expected result:** No access to the content. The login screen is shown with message M-05 (with the name of the relevant page).

#### TC-LOGIN-016: Logout and browser Back
- **Steps:** 1. Log in (D-01). 2. Open the menu and click Logout. 3. Click Back in the browser.
- **Expected result:** After Logout the login screen is shown. Back doesn't return to the products page as a logged-in user (message M-05 or the login screen is shown).

#### TC-LOGIN-017: Session survives a page refresh
- **Steps:** Log in (D-01) and refresh (F5) the products page.
- **Expected result:** The user stays logged in on the products page.

#### TC-LOGIN-018: SQL injection
- **Data:** D-06
- **Steps:** Enter the data in both fields and click Login.
- **Expected result:** Message M-01, no login, no server error or stack trace.

#### TC-LOGIN-019: XSS in the username field
- **Data:** D-07
- **Steps:** Enter the data and click Login.
- **Expected result:** The script doesn't run (no alert window), message M-01 is shown, and the screen stays intact.

#### TC-LOGIN-020: Very long input
- **Data:** D-08
- **Steps:** Enter 1,000 characters in each field and click Login.
- **Expected result:** Message M-01, no crash, and the layout doesn't break (the field doesn't "overflow" outside the form).

#### TC-LOGIN-021: Special users can log in
- **Data:** D-05
- **Steps:** For each of the users: log in with `secret_sauce`.
- **Expected result:** Login succeeds (the intentional faults of these users are **after** login, outside the scope of this document).

#### TC-LOGIN-022: Login time
- **Steps:** Measure the time from clicking Login until the products page is shown, for `standard_user` and for `performance_glitch_user`.
- **Expected result (per A-4):** Up to 3 seconds for `standard_user`. For `performance_glitch_user` an unusual time is recorded (expected; used to check that the tests handle waiting).

#### TC-LOGIN-023: Screen elements and texts
- **Steps:** Open the login screen.
- **Expected result:** Shown: the `Swag Labs` logo, a Username field with placeholder `Username`, a Password field with placeholder `Password`, a `Login` button, and the list of users and the password. The tab title is `Swag Labs`.

#### TC-LOGIN-024: Keyboard navigation and accessibility
- **Steps:** 1. Navigate with Tab only: Username, Password, Login. 2. Make a failed login with a screen reader on.
- **Expected result:** The Tab order is logical and every element has a visible focus. The error message is read out automatically (`role="alert"`), and the dismiss button has an accessible label (`Dismiss error`).

#### TC-LOGIN-025: Browser and resolution compatibility
- **Steps:** Run TC-LOGIN-001, 002 and 023 in every browser and resolution from section 4.
- **Expected result:** Same behavior in all of them, with no overlapping elements and no horizontal scrolling on mobile.

#### TC-LOGIN-026: Repeated failed attempts
- **Steps:** Make 10 failed login attempts in a row for `standard_user`, then log in with the correct password.
- **Expected result:** According to the decision on A-3. For now **recorded as a finding**: if there is no limit at all, a bug/security risk is opened (exposure to brute force).

## 9. Traceability matrix
| Requirement | Test cases |
|---|---|
| REQ-01 | 001, 012, 017, 021 |
| REQ-02 | 002, 003, 004, 009, 010 |
| REQ-03 | 005 |
| REQ-04 | 006, 007, 008 |
| REQ-05 | 011 |
| REQ-06 | 015, 016 |
| REQ-07 | 014 |
| REQ-08 | 018, 019, 020 |
| REQ-09 | 013, 023, 024, 025 |
| A-3, A-4 | 022, 026 |

## 10. Entry and exit criteria
**Entry:** The site is available, and the test users (D-01 and D-02) exist and are in the expected state.

**Exit:** 100% of P1 test cases passed. No open Critical or High bug on the login screen. All open questions in section 7 are closed or documented as an accepted risk.
