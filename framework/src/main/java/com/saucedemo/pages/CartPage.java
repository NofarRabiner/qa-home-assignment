package com.saucedemo.pages;

import com.saucedemo.model.Product;
import com.saucedemo.utils.PriceUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class CartPage extends BasePage {

    private static final By TITLE = dataTest("title");
    private static final By CART_ITEM = dataTest("inventory-item");
    private static final By ITEM_NAME = dataTest("inventory-item-name");
    private static final By ITEM_PRICE = dataTest("inventory-item-price");
    private static final By CHECKOUT_BUTTON = dataTest("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("/cart.html"));
        wait.until(ExpectedConditions.textToBe(TITLE, "Your Cart"));
        return this;
    }

    public List<Product> items() {
        return driver.findElements(CART_ITEM).stream()
                .map(item -> new Product(
                        item.findElement(ITEM_NAME).getText().trim(),
                        PriceUtils.parseAmount(item.findElement(ITEM_PRICE).getText())))
                .toList();
    }

    public CheckoutInformationPage checkout() {
        click(CHECKOUT_BUTTON);
        return new CheckoutInformationPage(driver).waitUntilLoaded();
    }
}
