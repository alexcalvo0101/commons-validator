# InetAddressValidator

Method: `InetAddressValidator.getInstance().isValid(String inetAddress)`
Oracle: Javadoc + IPv4 format (4 numbers 0–255) + IPv6 format (8 hex groups, `::`).

| Characteristic | Blocks | Base block | Boundary values |
| --- | --- | --- | --- |
| C1: type of address | b1 null, b2 no `.` and no `:` (also `""`), b3 IPv4 (has `.`, no `:`), b4 IPv6 (has `:`) | b3 | `""` |
| C2: number of groups | b1 correct (4 or 8), b2 too few, b3 too many, b4 fewer with `::` | b1 | 3 / 4 / 5 octets, 7 / 8 / 9 groups |
| C3: group values | b1 all valid, b2 invalid character, b3 out of range, b4 leading zero (`01`) | b1 | 255 / 256, `ffff` / `10000` |
| C4: suffix | b1 none, b2 valid (`/64`, `%eth0`), b3 invalid (`/129`) | b1 | `/128` / `/129` |

## Constraints
- If C1 is b1 or b2, C2, C3 and C4 don't apply.
- IPv4 can't have `::`, so C1 = b3 with C2 = b4 is infeasible.

## Number of tests
- ECC = 4
- BCC = 1 + 3 + 3 + 3 + 2 = 12
- PWC ≥ 4 × 4 = 16

Note: the Javadoc doesn't say what happens with `null`.
