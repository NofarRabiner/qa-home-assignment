# Task 2 – Framework and login tests

| File | Content |
|---|---|
| [LoginTest.java](src/test/java/com/saucedemo/login/LoginTest.java) | Valid login, wrong password, locked-out user, plus more negative cases from the STD |
| [BaseTest.java](../framework/src/main/java/com/saucedemo/base/BaseTest.java) | Opens the browser in `@BeforeMethod`, closes it in `@AfterMethod` (in the shared `framework` module) |

Test IDs (`TC-LOGIN-xxx`) refer to [task1-std/STD_Login.md](../task1-std/STD_Login.md).

```bash
./mvnw test -pl task2-login -am -Dheadless=true
```
