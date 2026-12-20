package com.saucedemo.config;

/**
 * Test accounts published on the SauceDemo login page.
 */
public enum TestUser {

    STANDARD("standard_user"),
    LOCKED_OUT("locked_out_user");

    /** SauceDemo uses one shared password for all demo users. */
    public static final String VALID_PASSWORD = "secret_sauce";

    private final String username;

    TestUser(String username) {
        this.username = username;
    }

    public String username() {
        return username;
    }

    public String password() {
        return VALID_PASSWORD;
    }
}
