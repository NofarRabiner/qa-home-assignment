package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CheckoutCompletePage extends BasePage {

    private static final By TITLE = dataTest("title");
    private static final By COMPLETE_HEADER = dataTest("complete-header");
    private static final By CART_BADGE = dataTest("shopping-cart-badge");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public CheckoutCompletePage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("/checkout-complete.html"));
        wait.until(ExpectedConditions.textToBe(TITLE, "Checkout: Complete!"));
        return this;
    }

    public String confirmationHeader() {
        return textOf(COMPLETE_HEADER);
    }

    public boolean isCartEmpty() {
        return !isPresent(CART_BADGE);
    }
}
