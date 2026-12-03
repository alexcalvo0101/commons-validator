# CreditCardValidator

Method: `new CreditCardValidator().isValid(String card)` (default: Amex, Visa, Mastercard, Discover)
Oracle: Javadoc (prefixes and lengths) + Luhn algorithm.

| Characteristic | Blocks | Base block | Boundary values |
| --- | --- | --- | --- |
| C1: characters | b1 null, b2 empty, b3 only digits, b4 has non-digits (`-`, space, letters) | b3 | `""`, `" "` |
| C2: card prefix | b1 Visa (`4`), b2 Mastercard (`51`-`55`, `2221`–`2720`), b3 Amex (`34`, `37`) or Discover (`6011`, `644`–`649`, `65`), b4 other prefix | b1 | `50`/`51`, `55`/`56`, `2220`/`2221`, `2720`/`2721` |
| C3: length | b1 correct for the card, b2 too short, b3 too long | b1 | Visa 13 and 16, Amex 15, Discover `6011` 16 and 17 (VALIDATOR-403), others 16 |
| C4: Luhn check digit | b1 correct, b2 wrong | b1 | - |

## Constraints
- If C1 is b1 or b2, C2, C3 and C4 don't apply.
- If C2 is b4 (unknown card), there is no correct length, so C3 doesn't apply.

## Number of tests
- ECC = 4
- BCC = 1 + 3 + 3 + 2 + 1 = 10
- PWC >= 4 x 4 = 16

## Phase 5 correction
- The first version of the model had "others 16" for Discover `6011`, taken from the Javadoc of the private field
  `DISCOVER_REGEX` (`6011xx (16)`). Since release 1.7, `6011` cards of 17 digits are accepted on purpose
  (VALIDATOR-403), so for `6011` the correct lengths are 16 and 17.
- Because of that, the PWC row `60111111111111113` (17 digits) was in C3=b1, not C3=b3. It was replaced by
  `601111111111111114` (18 digits, correct Luhn), expected `false`. See `docs/faults.md`, CC-1.
