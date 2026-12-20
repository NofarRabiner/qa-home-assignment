package com.saucedemo.utils;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Price helpers.
 * <p>
 * Money is always handled as {@link BigDecimal}: {@code double} cannot represent values such as
 * 0.1 exactly, so {@code 29.99 + 2.40} may not equal {@code 32.39}. Prices are never compared as
 * Strings either ("$9.99" &gt; "$15.99" lexicographically).
 */
public final class PriceUtils {

    /** A dollar amount anywhere in the text: "$29.99", "Item total: $7.99", "Tax: $0.64". */
    private static final Pattern DOLLAR_AMOUNT = Pattern.compile("\\$\\s*(\\d+(?:\\.\\d+)?)");

    private PriceUtils() {
    }

    /**
     * Extracts the single dollar amount from a UI text.
     *
     * @throws IllegalArgumentException if the text holds no amount or more than one
     */
    public static BigDecimal parseAmount(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Price text is null");
        }
        Matcher matcher = DOLLAR_AMOUNT.matcher(text);
        if (!matcher.find()) {
            throw new IllegalArgumentException("No dollar amount found in: '" + text + "'");
        }
        BigDecimal amount = new BigDecimal(matcher.group(1));
        if (matcher.find()) {
            throw new IllegalArgumentException("More than one dollar amount found in: '" + text + "'");
        }
        return amount;
    }
}
