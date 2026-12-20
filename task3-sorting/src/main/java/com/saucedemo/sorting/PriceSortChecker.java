package com.saucedemo.sorting;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Task 3 - checks whether a list of prices is sorted, without sorting it.
 */
public final class PriceSortChecker {

    private PriceSortChecker() {
    }

    /**
     * Checks whether the prices are sorted in the requested direction.
     * <p>
     * The check is non-strict: equal neighbours are allowed in both directions
     * (two products may cost the same). An empty or single-element list is sorted.
     *
     * @throws NullPointerException if the list, the order, or any price is null
     */
    public static boolean isSorted(List<BigDecimal> prices, SortOrder order) {
        Objects.requireNonNull(prices, "prices must not be null");
        Objects.requireNonNull(order, "order must not be null");
        for (int i = 0; i < prices.size(); i++) {
            Objects.requireNonNull(prices.get(i), "price at index " + i + " is null");
        }

        for (int i = 1; i < prices.size(); i++) {
            int comparison = prices.get(i - 1).compareTo(prices.get(i));
            boolean outOfOrder = order == SortOrder.ASCENDING ? comparison > 0 : comparison < 0;
            if (outOfOrder) {
                return false;
            }
        }
        return true;
    }
}
