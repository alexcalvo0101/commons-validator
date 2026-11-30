# CreditCardValidator

Method: `new CreditCardValidator().isValid(String card)` (default: Amex, Visa, Mastercard, Discover)
Oracle: Javadoc (prefixes and lengths) + Luhn algorithm.

| Characteristic | Blocks | Base block | Boundary values |
| --- | --- | --- | --- |
| C1: characters | b1 null, b2 empty, b3 only digits, b4 has non-digits (`-`, space, letters) | b3 | `""`, `" "` |
| C2: card prefix | b1 Visa (`4`), b2 Mastercard (`51`–`55`, `2221`–`2720`), b3 Amex (`34`, `37`) or Discover (`6011`, `644`–`649`, `65`), b4 other prefix | b1 | `50`/`51`, `55`/`56`, `2220`/`2221`, `2720`/`2721` |
| C3: length | b1 correct for the card, b2 too short, b3 too long | b1 | Visa 13 and 16, Amex 15, others 16 |
| C4: Luhn check digit | b1 correct, b2 wrong | b1 | — |

## Constraints
- If C1 is b1 or b2, C2, C3 and C4 don't apply.
- If C2 is b4 (unknown card), there is no correct length, so C3 doesn't apply.

## Number of tests
- ECC = 4
- BCC = 1 + 3 + 3 + 2 + 1 = 10
- PWC ≥ 4 × 4 = 16

Note: the Javadoc says Discover has 16 digits, but the code also accepts 17 for `6011`.
