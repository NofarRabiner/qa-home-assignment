package com.saucedemo.sorting;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;

/**
 * Task 3 - unit tests for {@link PriceSortChecker#isSorted(List, SortOrder)}. No browser involved.
 */
public class PriceSortCheckerTest {

    private static List<BigDecimal> prices(String... values) {
        return Arrays.stream(values).map(BigDecimal::new).toList();
    }

    @DataProvider(name = "cases")
    public Object[][] cases() {
        return new Object[][]{
                // description,                                  prices,                                        order,                expected
                {"ascending list",                               prices("7.99", "9.99", "15.99", "29.99", "49.99"), SortOrder.ASCENDING,  true},
                {"ascending list checked as descending",         prices("7.99", "9.99", "15.99", "29.99", "49.99"), SortOrder.DESCENDING, false},
                {"descending list",                              prices("49.99", "29.99", "15.99", "9.99", "7.99"), SortOrder.DESCENDING, true},
                {"descending list checked as ascending",         prices("49.99", "29.99", "15.99", "9.99", "7.99"), SortOrder.ASCENDING,  false},
                {"SauceDemo default (A-Z) order, ascending",     prices("29.99", "9.99", "15.99", "49.99", "7.99", "15.99"), SortOrder.ASCENDING,  false},
                {"SauceDemo default (A-Z) order, descending",    prices("29.99", "9.99", "15.99", "49.99", "7.99", "15.99"), SortOrder.DESCENDING, false},
                {"equal neighbours allowed in ascending",        prices("7.99", "15.99", "15.99", "29.99"),     SortOrder.ASCENDING,  true},
                {"equal neighbours allowed in descending",       prices("29.99", "15.99", "15.99", "7.99"),     SortOrder.DESCENDING, true},
                {"all equal is sorted both ways (asc)",          prices("5.00", "5.00", "5.00"),                SortOrder.ASCENDING,  true},
                {"all equal is sorted both ways (desc)",         prices("5.00", "5.00", "5.00"),                SortOrder.DESCENDING, true},
                {"only the middle is out of order (asc)",        prices("1.00", "3.00", "2.00", "4.00"),        SortOrder.ASCENDING,  false},
                {"first and last ordered but middle is not",     prices("1.00", "9.00", "2.00", "10.00"),       SortOrder.ASCENDING,  false},
                {"last pair out of order (desc)",                prices("9.00", "8.00", "7.00", "7.50"),        SortOrder.DESCENDING, false},
                {"numeric, not lexicographic: 9.99 < 15.99",     prices("9.99", "15.99", "100.00"),             SortOrder.ASCENDING,  true},
                {"numeric, not lexicographic: 100 > 15.99 desc", prices("100.00", "15.99", "9.99"),             SortOrder.DESCENDING, true},
                {"same value with different scale is equal",     prices("15.9", "15.90", "15.900"),             SortOrder.ASCENDING,  true},
                {"cent-level difference is detected",            prices("10.01", "10.00"),                      SortOrder.ASCENDING,  false},
                {"single element (asc)",                         prices("7.99"),                                SortOrder.ASCENDING,  true},
                {"single element (desc)",                        prices("7.99"),                                SortOrder.DESCENDING, true},
                {"empty list (asc)",                             prices(),                                      SortOrder.ASCENDING,  true},
                {"empty list (desc)",                            prices(),                                      SortOrder.DESCENDING, true},
        };
    }

    @Test(dataProvider = "cases")
    public void isSorted(String description, List<BigDecimal> prices, SortOrder order, boolean expected) {
        assertEquals(PriceSortChecker.isSorted(prices, order), expected, description + " " + prices + " " + order);
    }

    @Test
    public void inputListIsNotModified() {
        List<BigDecimal> input = new ArrayList<>(prices("3.00", "1.00", "2.00"));
        List<BigDecimal> copy = List.copyOf(input);

        PriceSortChecker.isSorted(input, SortOrder.ASCENDING);

        assertEquals(input, copy);
    }

    @Test
    public void largeSortedListIsRecognised() {
        List<BigDecimal> input = new ArrayList<>();
        for (int i = 0; i < 10_000; i++) {
            input.add(BigDecimal.valueOf(i, 2));
        }
        assertEquals(PriceSortChecker.isSorted(input, SortOrder.ASCENDING), true);

        Collections.reverse(input);
        assertEquals(PriceSortChecker.isSorted(input, SortOrder.DESCENDING), true);
        assertEquals(PriceSortChecker.isSorted(input, SortOrder.ASCENDING), false);
    }

    @Test
    public void nullListIsRejected() {
        assertThrows(NullPointerException.class, () -> PriceSortChecker.isSorted(null, SortOrder.ASCENDING));
    }

    @Test
    public void nullOrderIsRejected() {
        assertThrows(NullPointerException.class, () -> PriceSortChecker.isSorted(prices("1.00"), null));
    }

    @Test
    public void nullPriceInListIsRejected() {
        List<BigDecimal> withNull = Arrays.asList(new BigDecimal("1.00"), null, new BigDecimal("2.00"));
        assertThrows(NullPointerException.class, () -> PriceSortChecker.isSorted(withNull, SortOrder.ASCENDING));
    }
}
