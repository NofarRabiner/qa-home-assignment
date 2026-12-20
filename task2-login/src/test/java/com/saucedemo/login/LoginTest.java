package com.saucedemo.login;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.TestUser;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Task 2 - login scenarios. Test IDs refer to task1-std/STD_Login.md.
 */
public class LoginTest extends BaseTest {

    private static final String WRONG_CREDENTIALS_ERROR =
            "Epic sadface: Username and password do not match any user in this service";
    private static final String LOCKED_OUT_ERROR =
            "Epic sadface: Sorry, this user has been locked out.";

    @Test(groups = "ui", description = "TC-LOGIN-001: standard_user with a valid password reaches the Products page")
    public void validLoginOpensInventoryPage() {
        InventoryPage inventory = openLoginPage()
                .loginAs(TestUser.STANDARD.username(), TestUser.STANDARD.password());

        assertTrue(inventory.currentUrl().endsWith("/inventory.html"),
                "Unexpected URL after login: " + inventory.currentUrl());
        assertEquals(inventory.title(), "Products");
        assertFalse(inventory.products().isEmpty(), "Inventory page shows no products");
    }

    @Test(groups = "ui", description = "TC-LOGIN-002: a valid username with a wrong password is rejected")
    public void wrongPasswordIsRejected() {
        LoginPage loginPage = openLoginPage()
                .attemptLogin(TestUser.STANDARD.username(), "wrong_password");

        assertEquals(loginPage.errorMessage(), WRONG_CREDENTIALS_ERROR);
        assertStillOnLoginPage(loginPage);
    }

    @Test(groups = "ui", description = "TC-LOGIN-005: locked_out_user cannot log in even with the correct password")
    public void lockedOutUserIsBlocked() {
        LoginPage loginPage = openLoginPage()
                .attemptLogin(TestUser.LOCKED_OUT.username(), TestUser.LOCKED_OUT.password());

        assertEquals(loginPage.errorMessage(), LOCKED_OUT_ERROR);
        assertStillOnLoginPage(loginPage);
    }

    // ---- Additional negative cases from the STD (data-driven) ----

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"TC-LOGIN-003 unknown user", "no_such_user", TestUser.VALID_PASSWORD, WRONG_CREDENTIALS_ERROR},
                {"TC-LOGIN-006 empty username", "", TestUser.VALID_PASSWORD, "Epic sadface: Username is required"},
                {"TC-LOGIN-007 empty password", TestUser.STANDARD.username(), "", "Epic sadface: Password is required"},
                {"TC-LOGIN-008 both fields empty", "", "", "Epic sadface: Username is required"},
                {"TC-LOGIN-009 password is case sensitive", TestUser.STANDARD.username(), "SECRET_SAUCE", WRONG_CREDENTIALS_ERROR},
        };
    }

    @Test(groups = "ui", dataProvider = "invalidCredentials",
            description = "STD negative cases: the correct error message is shown and the user stays on the login page")
    public void invalidCredentialsShowExpectedError(String caseName, String username, String password,
                                                    String expectedError) {
        LoginPage loginPage = openLoginPage().attemptLogin(username, password);

        assertEquals(loginPage.errorMessage(), expectedError, caseName);
        assertStillOnLoginPage(loginPage);
    }

    private static void assertStillOnLoginPage(LoginPage loginPage) {
        assertFalse(loginPage.currentUrl().contains("/inventory.html"),
                "User must not reach the inventory page");
        assertTrue(loginPage.isLoginFormDisplayed(), "Login form should still be displayed");
    }
}
