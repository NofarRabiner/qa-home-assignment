package com.saucedemo.model;

import java.math.BigDecimal;

/**
 * A product as displayed in the UI (inventory list, cart, checkout overview).
 */
public record Product(String name, BigDecimal price) {

    @Override
    public String toString() {
        return name + " ($" + price.toPlainString() + ")";
    }
}
