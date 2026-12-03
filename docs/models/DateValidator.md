# DateValidator

Method: `DateValidator.getInstance().isValid(String value, String pattern)`
Oracle: Javadoc + calendar (month lengths, leap years). Tests fix `Locale` and `TimeZone`.

| Characteristic | Blocks | Base block | Boundary values |
| --- | --- | --- | --- |
| C1: value | b1 null, b2 empty or spaces, b3 matches the pattern, b4 doesn't match (other separators, extra characters) | b3 | - |
| C2: pattern | b1 numbers (`yyyy-MM-dd`), b2 with text (`dd MMM yyyy`), b3 null (default format), b4 invalid pattern | b1 | - |
| C3: day and month | b1 normal day (15), b2 last day of the month, b3 day after the last one (31 April, 30 February), b4 out of range (month 13, day 32) | b1 | day 28, 29, 30, 31, 32; month 0, 12, 13 |
| C4: year | b1 normal (2026), b2 leap (2024), b3 century not leap (1900), b4 leap century (2000) | b1 | 1900, 2000, 2024 |

## Constraints
- If C1 is b1, b2 or b4, C3 and C4 don't apply.
- If C2 is b4, C3 and C4 don't apply.
- 29 February is b2 in a leap year and b3 in a normal year, so C3 and C4 depend on each other.

## Number of tests
- ECC = 4
- BCC = 1 + 3 + 3 + 3 + 3 = 13
- PWC >= 4 x 4 = 16

## Phase 5 correction
- Expected outcome of C2=b4 (invalid pattern): the Javadoc of `isValid(value, pattern)` does not promise `false` for
  an invalid pattern. The pattern is a `SimpleDateFormat` pattern, and `SimpleDateFormat` documents an
  `IllegalArgumentException` for an invalid one, so that exception is the expected outcome. The rows with C2=b4 and a
  non-blank value (BCC 1 row, PWC 2 rows) now use `assertThrows`. See `docs/faults.md`, DATE-1.
- With C1=b1 or b2 (null or blank value) the value is rejected before the pattern is used, so those combinations
  still expect `false`. This also means that ECC, which pairs C2=b4 with C1=b1, never used the invalid pattern.
