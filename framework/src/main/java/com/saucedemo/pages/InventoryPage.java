package com.saucedemo.pages;

import com.saucedemo.model.Product;
import com.saucedemo.model.SortOption;
import com.saucedemo.utils.PriceUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

public class InventoryPage extends BasePage {

    private static final String EXPECTED_TITLE = "Products";

    private static final By TITLE = dataTest("title");
    private static final By INVENTORY_ITEM = dataTest("inventory-item");
    private static final By ITEM_NAME = dataTest("inventory-item-name");
    private static final By ITEM_PRICE = dataTest("inventory-item-price");
    private static final By ADD_TO_CART_BUTTON = By.cssSelector("button[data-test^='add-to-cart']");
    private static final By SORT_DROPDOWN = dataTest("product-sort-container");
    private static final By CART_BADGE = dataTest("shopping-cart-badge");
    private static final By CART_LINK = dataTest("shopping-cart-link");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public InventoryPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("/inventory.html"));
        wait.until(ExpectedConditions.textToBe(TITLE, EXPECTED_TITLE));
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(INVENTORY_ITEM));
        return this;
    }

    public String title() {
        return textOf(TITLE);
    }

    /** Reads every product card currently rendered on the page, in display order. */
    public List<Product> products() {
        return driver.findElements(INVENTORY_ITEM).stream()
                .map(item -> new Product(
                        item.findElement(ITEM_NAME).getText().trim(),
                        PriceUtils.parseAmount(item.findElement(ITEM_PRICE).getText())))
                .toList();
    }

    public List<BigDecimal> prices() {
        return products().stream().map(Product::price).toList();
    }

    public List<String> names() {
        return products().stream().map(Product::name).toList();
    }

    /**
     * Selects a sort option and waits until the dropdown reports it as selected.
     * The list is re-rendered on change, so product elements must be re-read after this call.
     */
    public InventoryPage sortBy(SortOption option) {
        new Select(visible(SORT_DROPDOWN)).selectByValue(option.value());
        wait.until(d -> option.value().equals(selectedSortValue()));
        return this;
    }

    public String selectedSortValue() {
        return new Select(driver.findElement(SORT_DROPDOWN)).getFirstSelectedOption().getDomAttribute("value");
    }

    public InventoryPage addToCart(String productName) {
        WebElement item = driver.findElements(INVENTORY_ITEM).stream()
                .filter(card -> card.findElement(ITEM_NAME).getText().trim().equals(productName))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Product not found on page: " + productName));
        int itemsBefore = cartCount();
        item.findElement(ADD_TO_CART_BUTTON).click();
        wait.until(d -> cartCount() == itemsBefore + 1);
        return this;
    }

    /** Number shown on the cart badge; 0 when the badge is not displayed. */
    public int cartCount() {
        List<WebElement> badge = driver.findElements(CART_BADGE);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.get(0).getText().trim());
    }

    public CartPage openCart() {
        click(CART_LINK);
        return new CartPage(driver).waitUntilLoaded();
    }
}
