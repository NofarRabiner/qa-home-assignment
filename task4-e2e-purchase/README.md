# Task 4 – End-to-end purchase

| File | Content |
|---|---|
| [PurchaseE2ETest.java](src/test/java/com/saucedemo/purchase/PurchaseE2ETest.java) | Finds the cheapest product, adds it to the cart, checks out, verifies `Total == Item total + Tax` and finishes the order |

Amounts are parsed to `BigDecimal` and compared with `compareTo`, so a one-cent difference fails the test.

```bash
./mvnw test -pl task4-e2e-purchase -am -Dheadless=true
```
