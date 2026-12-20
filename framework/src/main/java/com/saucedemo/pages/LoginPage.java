package com.saucedemo.pages;

import com.saucedemo.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("user-name");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");
    private static final By ERROR_MESSAGE = dataTest("error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(Config.baseUrl());
        visible(USERNAME);
        return this;
    }

    /** Logs in with credentials that are expected to succeed. */
    public InventoryPage loginAs(String username, String password) {
        submit(username, password);
        return new InventoryPage(driver).waitUntilLoaded();
    }

    /** Submits credentials that are expected to be rejected; stays on the login page. */
    public LoginPage attemptLogin(String username, String password) {
        submit(username, password);
        return this;
    }

    public String errorMessage() {
        return textOf(ERROR_MESSAGE);
    }

    public boolean isErrorDisplayed() {
        return isPresent(ERROR_MESSAGE) && driver.findElement(ERROR_MESSAGE).isDisplayed();
    }

    public boolean isLoginFormDisplayed() {
        return isPresent(LOGIN_BUTTON) && driver.findElement(LOGIN_BUTTON).isDisplayed();
    }

    private void submit(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
    }
}
