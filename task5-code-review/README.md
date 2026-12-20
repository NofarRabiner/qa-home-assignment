# Task 5 – Code review

| File | Content |
|---|---|
| [OldTest.java.txt](OldTest.java.txt) | The original code, as given (kept as `.txt` so it is not compiled) |
| [CODE_REVIEW.md](CODE_REVIEW.md) | The issues found, their severity and how each was fixed |
| [ReviewedTest.java](src/test/java/com/saucedemo/review/ReviewedTest.java) | The fixed test |

`ReviewedTest` reuses `PriceSortChecker` from [task3-sorting](../task3-sorting). AI usage, including the rejected
suggestions, is in [AI_REPORT.md](../AI_REPORT.md).

```bash
./mvnw test -pl task5-code-review -am -Dtest=ReviewedTest -Dheadless=true
```
