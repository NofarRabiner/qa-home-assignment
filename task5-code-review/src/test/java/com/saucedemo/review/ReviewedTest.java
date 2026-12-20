package com.saucedemo.review;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.TestUser;
import com.saucedemo.model.SortOption;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.sorting.PriceSortChecker;
import com.saucedemo.sorting.SortOrder;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Task 5 - fixed version of OldTest (original code: OldTest.java.txt,
 * full review: CODE_REVIEW.md).
 * <p>
 * Same intent as the original: log in, sort by "Price (low to high)" and verify the order.
 * Issues fixed (numbers match CODE_REVIEW.md):
 * <ol>
 *   <li>#1 Static driver created at class-load and never quit -> per-test driver from BaseTest
 *       (@BeforeMethod / @AfterMethod with quit()).</li>
 *   <li>#2 Absolute XPath for the username -> stable id locators inside LoginPage.</li>
 *   <li>#3 Thread.sleep(5000) -> explicit waits (page load and sort selection).</li>
 *   <li>#4 Prices read before the sort was applied -> prices are read after sorting.</li>
 *   <li>#5 Only first and last prices compared -> the whole list is checked.</li>
 *   <li>#6 Prices compared as Strings -> parsed to BigDecimal and compared numerically.</li>
 *   <li>#7 No real assertion (assertTrue(true)) -> asserts the actual result.</li>
 *   <li>#8 catch (Exception) swallowed every failure -> exceptions propagate and fail the test.</li>
 *   <li>#9 Meaningless name test1 -> descriptive name and description.</li>
 * </ol>
 */
public class ReviewedTest extends BaseTest {

    @Test(groups = "ui", description = "After sorting by 'Price (low to high)' all prices appear in ascending order")
    public void productsAreSortedByPriceLowToHigh() {
        InventoryPage inventory = loginAs(TestUser.STANDARD)
                .sortBy(SortOption.PRICE_LOW_TO_HIGH);

        List<BigDecimal> prices = inventory.prices();

        assertEquals(inventory.selectedSortValue(), SortOption.PRICE_LOW_TO_HIGH.value());
        assertTrue(prices.size() > 1, "Need at least two products to verify sorting, found: " + prices);
        assertTrue(PriceSortChecker.isSorted(prices, SortOrder.ASCENDING),
                "Prices are not sorted low to high: " + prices);
    }
}
