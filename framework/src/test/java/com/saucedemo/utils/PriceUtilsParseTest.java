package com.saucedemo.utils;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;

/**
 * Unit tests for {@link PriceUtils#parseAmount(String)} - used to read prices and totals from the UI.
 */
public class PriceUtilsParseTest {

    @DataProvider(name = "validTexts")
    public Object[][] validTexts() {
        return new Object[][]{
                {"$29.99", "29.99"},
                {"$7.99", "7.99"},
                {"$100", "100"},
                {"Item total: $7.99", "7.99"},
                {"Tax: $0.64", "0.64"},
                {"Total: $8.63", "8.63"},
                {"  $ 15.99  ", "15.99"},
        };
    }

    @Test(dataProvider = "validTexts")
    public void parsesDollarAmount(String text, String expected) {
        BigDecimal actual = PriceUtils.parseAmount(text);
        assertEquals(actual, new BigDecimal(expected), "Parsed from '" + text + "'");
    }

    @Test
    public void keepsExactDecimalValue() {
        // 0.1 + 0.2 != 0.3 with double; with BigDecimal parsed from text it is exact.
        BigDecimal sum = PriceUtils.parseAmount("$0.10").add(PriceUtils.parseAmount("$0.20"));
        assertEquals(sum.compareTo(new BigDecimal("0.30")), 0);
    }

    @DataProvider(name = "invalidTexts")
    public Object[][] invalidTexts() {
        return new Object[][]{
                {null},
                {""},
                {"29.99"},
                {"Free"},
                {"$"},
                {"Item total: $7.99, Tax: $0.64"},
        };
    }

    @Test(dataProvider = "invalidTexts")
    public void rejectsTextWithoutExactlyOneAmount(String text) {
        assertThrows(IllegalArgumentException.class, () -> PriceUtils.parseAmount(text));
    }
}
