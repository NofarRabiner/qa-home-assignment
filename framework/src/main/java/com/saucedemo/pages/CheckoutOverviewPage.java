package com.saucedemo.pages;

import com.saucedemo.model.Product;
import com.saucedemo.utils.PriceUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.math.BigDecimal;
import java.util.List;

/** Checkout step two: order summary with Item total, Tax and Total. */
public class CheckoutOverviewPage extends BasePage {

    private static final By TITLE = dataTest("title");
    private static final By CART_ITEM = dataTest("inventory-item");
    private static final By ITEM_NAME = dataTest("inventory-item-name");
    private static final By ITEM_PRICE = dataTest("inventory-item-price");
    private static final By ITEM_TOTAL = dataTest("subtotal-label");
    private static final By TAX = dataTest("tax-label");
    private static final By TOTAL = dataTest("total-label");
    private static final By FINISH_BUTTON = dataTest("finish");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutOverviewPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("/checkout-step-two.html"));
        wait.until(ExpectedConditions.textToBe(TITLE, "Checkout: Overview"));
        return this;
    }

    public List<Product> items() {
        return driver.findElements(CART_ITEM).stream()
                .map(item -> new Product(
                        item.findElement(ITEM_NAME).getText().trim(),
                        PriceUtils.parseAmount(item.findElement(ITEM_PRICE).getText())))
                .toList();
    }

    /** "Item total: $7.99" -> 7.99 */
    public BigDecimal itemTotal() {
        return PriceUtils.parseAmount(textOf(ITEM_TOTAL));
    }

    /** "Tax: $0.64" -> 0.64 */
    public BigDecimal tax() {
        return PriceUtils.parseAmount(textOf(TAX));
    }

    /** "Total: $8.63" -> 8.63 */
    public BigDecimal total() {
        return PriceUtils.parseAmount(textOf(TOTAL));
    }

    public CheckoutCompletePage finish() {
        click(FINISH_BUTTON);
        return new CheckoutCompletePage(driver).waitUntilLoaded();
    }
}
