# IBANValidator

Method: `IBANValidator.getInstance().isValid(String code)`
Oracle: Javadoc (country code, length, digits/uppercase letters, check digits) + ISO 13616 (MOD 97).

| Characteristic | Blocks | Base block | Boundary values |
| --- | --- | --- | --- |
| C1: country code | b1 null, b2 less than 2 characters (also `""`), b3 known country (`ES`), b4 unknown or lowercase (`XX`, `es`) | b3 | 1 / 2 characters |
| C2: length | b1 correct for the country, b2 too short, b3 too long | b1 | ES 23 / 24 / 25 |
| C3: characters | b1 match the country format, b2 lowercase letters, b3 other wrong characters (space, symbol) | b1 | - |
| C4: check digits | b1 correct, b2 wrong, b3 `00`, `01` or `99` | b1 | `00`, `01`, `02`, `98`, `99` |

## Constraints
- If C1 is not b3, there is no country, so C2, C3 and C4 don't apply.
- With a symbol in C3 (b3) the check digits can't be correct, so C3 = b3 with C4 = b1 is infeasible.

## Number of tests
- ECC = 4
- BCC = 1 + 3 + 2 + 2 + 2 = 10
- PWC >= 4 x 3 = 12
