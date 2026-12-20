package com.saucedemo.purchase;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.TestUser;
import com.saucedemo.model.Product;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.CheckoutCompletePage;
import com.saucedemo.pages.CheckoutOverviewPage;
import com.saucedemo.pages.InventoryPage;
import org.testng.Reporter;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Task 4 - end-to-end purchase of the cheapest product.
 */
public class PurchaseE2ETest extends BaseTest {

    @Test(groups = "ui", description = "Buy the cheapest product found on the page; Total must equal Item total + Tax")
    public void purchaseCheapestProduct() {
        InventoryPage inventory = loginAs(TestUser.STANDARD);

        // 1. Read every product and let the code decide which one is the cheapest.
        List<Product> products = inventory.products();
        assertFalse(products.isEmpty(), "No products found on the inventory page");
        Product cheapest = products.stream()
                .min(Comparator.comparing(Product::price))
                .orElseThrow();
        Reporter.log("Products on page: " + products, true);
        Reporter.log("Cheapest product: " + cheapest, true);

        // 2. Add it to the cart and verify the cart holds exactly that product.
        inventory.addToCart(cheapest.name());
        assertEquals(inventory.cartCount(), 1, "Cart badge count");

        CartPage cart = inventory.openCart();
        assertEquals(cart.items(), List.of(cheapest), "Cart content");

        // 3. Checkout.
        CheckoutOverviewPage overview = cart.checkout()
                .continueWith("Israel", "Israeli", "6100000");
        assertEquals(overview.items(), List.of(cheapest), "Checkout overview content");

        // 4. Verify the totals with exact decimal arithmetic (BigDecimal, not double).
        BigDecimal itemTotal = overview.itemTotal();
        BigDecimal tax = overview.tax();
        BigDecimal total = overview.total();
        Reporter.log("Item total=" + itemTotal + ", Tax=" + tax + ", Total=" + total, true);

        assertEquals(itemTotal.compareTo(cheapest.price()), 0,
                "Item total " + itemTotal + " should equal the product price " + cheapest.price());
        assertEquals(total.compareTo(itemTotal.add(tax)), 0,
                "Total " + total + " should equal Item total " + itemTotal + " + Tax " + tax);

        // 5. Complete the purchase.
        CheckoutCompletePage complete = overview.finish();
        assertEquals(complete.confirmationHeader(), "Thank you for your order!");
        assertTrue(complete.isCartEmpty(), "Cart should be empty after the order is completed");
    }
}
