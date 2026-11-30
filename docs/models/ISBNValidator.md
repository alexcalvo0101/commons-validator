# ISBNValidator

Method: `ISBNValidator.getInstance().isValid(String code)`
Oracle: Javadoc (ISBN-10 or ISBN-13, groups with `-` or space) + ISO 2108 (check digits).

| Characteristic | Blocks | Base block | Boundary values |
| --- | --- | --- | --- |
| C1: ISBN type | b1 null, b2 ISBN-10, b3 ISBN-13 (`978`/`979`), b4 other (empty, wrong length, other prefix) | b3 | 9 / 10 / 11 and 12 / 13 / 14 digits; prefix `977` / `978` / `979` / `980` |
| C2: separators | b1 none, b2 correct (`978-0-306-40615-7`), b3 wrong (double `-`, wrong groups, other character) | b1 | - |
| C3: check digit | b1 correct, b2 correct and written as `X`, b3 wrong | b1 | check digit ± 1 |

## Constraints
- If C1 is b1 or b4, C2 and C3 don't apply.
- `X` only exists in ISBN-10, so C1 = b3 with C3 = b2 is infeasible.

## Number of tests
- ECC = 4
- BCC = 1 + 3 + 2 + 2 = 8
- PWC >= 4 x 3 = 12
