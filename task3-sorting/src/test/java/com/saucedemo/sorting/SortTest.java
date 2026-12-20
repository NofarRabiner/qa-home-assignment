package com.saucedemo.sorting;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.TestUser;
import com.saucedemo.model.Product;
import com.saucedemo.model.SortOption;
import com.saucedemo.pages.InventoryPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Task 3 - product sorting by price ("lohi" and "hilo").
 */
public class SortTest extends BaseTest {

    @DataProvider(name = "priceSortOptions")
    public Object[][] priceSortOptions() {
        return new Object[][]{
                {SortOption.PRICE_LOW_TO_HIGH, SortOrder.ASCENDING},
                {SortOption.PRICE_HIGH_TO_LOW, SortOrder.DESCENDING},
        };
    }

    @Test(groups = "ui", dataProvider = "priceSortOptions",
            description = "Sorting by price orders all products correctly and keeps the same product set")
    public void sortByPrice(SortOption option, SortOrder expectedOrder) {
        InventoryPage inventory = loginAs(TestUser.STANDARD);
        List<Product> beforeSort = inventory.products();

        // Guard: if the default order already matched, this test could never fail.
        assertFalse(PriceSortChecker.isSorted(prices(beforeSort), expectedOrder),
                "Precondition failed: default list is already sorted " + expectedOrder
                        + ", so the test would not prove anything");

        inventory.sortBy(option);
        List<Product> afterSort = inventory.products(); // re-read: the list was re-rendered

        assertEquals(inventory.selectedSortValue(), option.value(), "Dropdown selection");
        assertTrue(PriceSortChecker.isSorted(prices(afterSort), expectedOrder),
                "Prices are not sorted " + expectedOrder + " after choosing '" + option.label()
                        + "': " + prices(afterSort));
        assertEquals(sortedByName(afterSort), sortedByName(beforeSort),
                "Sorting must not add, remove or change products");
    }

    private static List<BigDecimal> prices(List<Product> products) {
        return products.stream().map(Product::price).toList();
    }

    private static List<Product> sortedByName(List<Product> products) {
        return products.stream().sorted(Comparator.comparing(Product::name)).toList();
    }
}
