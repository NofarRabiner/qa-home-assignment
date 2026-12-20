# Task 3 – Sorting

| File | Content |
|---|---|
| [PriceSortChecker.java](src/main/java/com/saucedemo/sorting/PriceSortChecker.java) | `isSorted(prices, order)` – checks a price list is ascending or descending, without sorting it |
| [SortTest.java](src/test/java/com/saucedemo/sorting/SortTest.java) | UI test for "Price (low to high)" (`lohi`) and "Price (high to low)" (`hilo`) |
| [PriceSortCheckerTest.java](src/test/java/com/saucedemo/sorting/PriceSortCheckerTest.java) | Unit tests for `isSorted`, no browser |

```bash
# Unit tests only (no browser)
./mvnw test -pl task3-sorting -am -DexcludedGroups=ui

# Unit + UI
./mvnw test -pl task3-sorting -am -Dheadless=true
```
