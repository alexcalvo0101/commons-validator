# EmailValidator

Method: `EmailValidator.getInstance().isValid(String email)`
Oracle: Javadoc (null is invalid) + email format (RFC 5321/5322).

| Characteristic | Blocks | Base block | Boundary values |
| --- | --- | --- | --- |
| C1: input shape | b1 null, b2 empty, b3 no `@`, b4 has `@` | b4 | `""`, `"@"` |
| C2: local part (before `@`) | b1 normal (`john.doe`), b2 quoted (`"john doe"`), b3 invalid (empty, double dot, space…), b4 longer than 64 | b1 | length 64 / 65 |
| C3: domain (after `@`) | b1 normal domain (`example.com`), b2 IPv4 in brackets, b3 IPv6 in brackets, b4 invalid domain | b1 | octet 255 / 256 |
| C4: ends with `.` | b1 yes, b2 no | b2 | `example.com.` |

## Constraints
- If C1 is b1, b2 or b3, there is no local part or domain, so C2, C3 and C4 don't apply.

## Number of tests
- ECC = 4
- BCC = 1 + 3 + 3 + 3 + 1 = 11
- PWC >= 4 x 4 = 16
