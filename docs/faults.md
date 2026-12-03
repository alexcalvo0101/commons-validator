# Faults and failing tests (Phase 5)

Investigation of every ISP test (suite O) that failed. Each failure was classified with the Javadoc of
Commons Validator 1.11.0 and the format specification, never with the code's output alone:

- **Confirmed fault**: the implementation contradicts its contract.
- **Documented behaviour**: the project documents that behaviour on purpose.
- **Error in our oracle**: our expected value was wrong. The test is corrected and the correction is written down here.

Owners: Alex (EmailValidator, InetAddressValidator, CreditCardValidator), María (IBANValidator, ISBNValidator, DateValidator).

## How the failures were found

First run of the 18 ISP test classes, before any correction (JDK Temurin 21.0.13, 2026-12-02):

```
mvn clean test -Drat.skip=true -Dtest="*Isp*Test" -Dmaven.test.failure.ignore=true
```

```
[ERROR] Failures:
[ERROR]   CreditCardValidatorIspPwcTest.isValid:49 expected: <false> but was: <true>
[ERROR] Errors:
[ERROR]   DateValidatorIspBccTest.isValid:34 » IllegalArgument Illegal pattern character 'q'
[ERROR]   DateValidatorIspPwcTest.isValid:52 » IllegalArgument Illegal pattern character 'q'
[ERROR]   DateValidatorIspPwcTest.isValid:52 » IllegalArgument Illegal pattern character 'q'
[ERROR]   InetAddressValidatorIspBccTest.isValid:45 » NullPointer Cannot invoke "String.split(String, int)" because "inet6Address" is null
[ERROR]   InetAddressValidatorIspEccTest.isValid:39 » NullPointer Cannot invoke "String.split(String, int)" because "inet6Address" is null
[ERROR]   InetAddressValidatorIspPwcTest.isValid:52 » NullPointer Cannot invoke "String.split(String, int)" because "inet6Address" is null
[ERROR] Tests run: 203, Failures: 1, Errors: 6, Skipped: 0
```

## Summary

| ID | Class (owner) | Failing tests in the first run | Classification | Action |
| --- | --- | --- | --- | --- |
| INET-1 | InetAddressValidator (Alex) | `InetAddressValidatorIspEccTest` [5], `InetAddressValidatorIspBccTest` [2], `InetAddressValidatorIspPwcTest` [17] | **Confirmed fault** | Tests kept as they are: they still fail |
| INET-2 | InetAddressValidator (Alex) | none: found while analysing uncovered line 188, not by a test of E or O | **Confirmed fault** | Documented only; no test added to O (see below) |
| CC-1 | CreditCardValidator (Alex) | `CreditCardValidatorIspPwcTest` [9] | **Documented behaviour** (VALIDATOR-403); our block boundary was wrong | Test value corrected |
| DATE-1 | DateValidator (María) | `DateValidatorIspBccTest` [7], `DateValidatorIspPwcTest` [17] and [29] | **Error in our oracle** | Expected outcome corrected to `IllegalArgumentException` |
| — | EmailValidator (Alex) | none | No fault found | — |
| — | IBANValidator (María) | none | No fault found | — |
| — | ISBNValidator (María) | none | No fault found | — |

After the corrections, suite O has 203 tests and 3 of them fail: the three INET-1 tests. E+O has 715 tests with the
same 3 failures. That is what `results/results.csv` reports.

Criterion that revealed each one:
- INET-1 was found by ECC, BCC and PWC, because all three include the `null` block of C1.
- CC-1 was found only by PWC, because it is the only criterion that combines Discover (C2=b3) with "too long" (C3=b3).
- DATE-1 was found by BCC and PWC but not by ECC. ECC paired the invalid pattern (C2=b4) with a `null` value
  (C1=b1). The validator rejects a `null` value before it reads the pattern, so the invalid pattern was never used:
  the `null` block masked it.

---

## INET-1: `InetAddressValidator.isValid(null)` throws `NullPointerException` (confirmed fault)

| Field | Value |
| --- | --- |
| Method | `InetAddressValidator.getInstance().isValid(String inetAddress)` |
| Input | `null` (block C1=b1) |
| Expected | `false` |
| Actual | `java.lang.NullPointerException: Cannot invoke "String.split(String, int)" because "inet6Address" is null` |
| Failing tests | `InetAddressValidatorIspEccTest` [5], `InetAddressValidatorIspBccTest` [2], `InetAddressValidatorIspPwcTest` [17] (row `, false, 'C1=b1 (C2-C4 N/A)'`) |
| Where | `InetAddressValidator.java:137` (`inet6Address.split("/", -1)` in `isValidInet6Address`), called from `isValid` at line 94 |

Stack trace (from `results/O/surefire-reports/`):

```
java.lang.NullPointerException: Cannot invoke "String.split(String, int)" because "inet6Address" is null
    at org.apache.commons.validator.routines.InetAddressValidator.isValidInet6Address(InetAddressValidator.java:137)
    at org.apache.commons.validator.routines.InetAddressValidator.isValid(InetAddressValidator.java:94)
```

**Why it is a fault and not documented behaviour.**
- The Javadoc of `isValid` says it "Tests if the specified string is a valid IPv4 or IPv6 address" and that it returns
  "true if the string validates as an IP address". It declares no exception, so the method is a boolean predicate.
- The method contradicts itself. `isValid` is `isValidInet4Address(s) || isValidInet6Address(s)`. The IPv4 half
  already treats `null` as invalid (`IPV4_VALIDATOR.match(null)` returns `null`, so `isValidInet4Address(null)` is
  `false`). The IPv6 half then dereferences the same `null` without checking it.
- It is inconsistent with the rest of the package. `EmailValidator.isValid(null)` (documented: "A null value is
  considered invalid"), `IBANValidator`, `ISBNValidator`, `CreditCardValidator` and `DateValidator` all return `false`
  for `null`.
- Javadoc does not mention the null case. In the report we have to say that the oracle comes from the boolean
  contract and from those consistency arguments, not from an explicit sentence.

**How to reproduce.**

```
mvn clean test -Drat.skip=true -Dtest=InetAddressValidatorIspBccTest
```

Or directly: `InetAddressValidator.getInstance().isValid(null)`. `isValidInet6Address(null)` fails the same way.

**Already reported?** We searched the Commons Validator Jira on 2026-12-02 for `InetAddressValidator`,
`isValidInet6Address`, and the words `null`, `NPE` and `NullPointerException` in the summary
(`issues.apache.org/jira`, project VALIDATOR). No issue reports this behaviour. The closest ones are different
problems:
- VALIDATOR-409, IPv6 with a zone id, closed as Cannot Reproduce;
- VALIDATOR-419 and VALIDATOR-445, IPv6 formats;
- VALIDATOR-294, an NPE in `CodeValidator`, already fixed.

The fault is still present in the `master` branch of our fork (last commit `2db9d7be`, 2026-11-17).

**Possible fix (not applied: we do not change the library):** return `false` at the start of `isValidInet6Address`
when the argument is `null`, as `isValidInet4Address` does through `RegexValidator`.

---

## INET-2: IPv6 group made only of whitespace is accepted (confirmed fault, found by the coverage analysis)

| Field | Value |
| --- | --- |
| Method | `InetAddressValidator.getInstance().isValid(String inetAddress)` (`isValidInet6Address`) |
| Inputs | `1: :3:4:5:6:7:8`, `1:2:3:4:5:6:7: ` (last group is a space), ` :2:3:4:5:6:7:8`, `1:2::4: :6`, `1::2: ` |
| Expected | `false`: RFC 4291 section 2.2 defines each group as one to four hexadecimal digits, and the Javadoc says the method validates an IPv6 address |
| Actual | `true` for all of them |
| Failing test | none. Neither suite E nor suite O has an input with a whitespace-only group |

**How it was found.** While explaining the uncovered code (`docs/uncovered-code.md`), we looked at why line 188
(`if (emptyOctets > 1)`) never takes its `true` branch. `isValidInet6Address` decides that a group is "empty" with
`GenericValidator.isBlankOrNull(octet)`, which also returns `true` for a group made of spaces. An empty group is meant
to come from `::`. The loop then still counts that group with `validOctets++` (line 223), so 7 hexadecimal groups
plus 1 space group reach 8 groups and the address is accepted without `::`. Only two blank groups in a row are
rejected (line 188): `1: : :4:5:6:7:8` gives `false`.

**How to reproduce** (after `mvn test-compile`, with JDK 21):

```
jshell --class-path target/classes
> org.apache.commons.validator.routines.InetAddressValidator.getInstance().isValid("1: :3:4:5:6:7:8")
$1 ==> true
```

**Relation to our model.** In our model, a space belongs to C3=b2 ("invalid character"), but our tests used `g` as
the representative value of that block. ISP assumes that all values of a block behave the same. Here they do not:
`g` is rejected by the hexadecimal check (lines 207–212), while a space never reaches that check. This is a
limitation of choosing one value per block, and it is worth discussing in the report.

**Already reported?** We searched Jira on 2026-12-02 (`IPv6 whitespace`, `IPv6 space`, `IPv6 blank`,
`isBlankOrNull`, `InetAddressValidator space`) and found no issue about it. `master` (`2db9d7be`) has the same code.

**Decision.** We did not add a test to suite O, because O must contain only the tests derived from the models and the
measured numbers would change. If we want a failing test as evidence, it can go in a separate class whose name does
not match `*Isp*Test`, so the measurements do not change.

---

## CC-1: 17-digit Discover card starting with 6011 is accepted (documented behaviour, block corrected)

| Field | Value |
| --- | --- |
| Method | `new CreditCardValidator().isValid(String card)` |
| Input (original test) | `60111111111111113`: Discover prefix `6011`, 17 digits, correct Luhn check digit |
| Expected by our test | `false` (we put it in C3=b3, "too long") |
| Actual | `true` |
| Failing test | `CreditCardValidatorIspPwcTest` [9] (`'C1=b3 C2=b3 C3=b3 C4=b1 (Discover 6011, 17 digits)'`) |

**Investigation.** Our model took the Discover length from the Javadoc of the private field `DISCOVER_REGEX`, which
says `6011xx (16)`. The regex below that Javadoc is `^(6011\d{12,13})$`, which accepts 16 **or 17** digits. Git
history and the project's change log show that this is intentional:

- Commit `c9202acf` (2020-07-28), "VALIDATOR-403 DISCOVER 6011 17 digits", changed `6011\d{12}` to `6011\d{12,13}`.
- `src/changes/changes.xml`, release 1.7 (2020-08-07): *"Accept Discover cards of 17 digits long that start with
  6011"* (issue VALIDATOR-403, type fix).
- The existing suite E already accepts it: `CreditCardValidatorTest` lists `"60115564485789458", // VALIDATOR-403` as
  a valid card, and checks that 18 digits with `6011` are rejected (`"Length 18-6011"`).

So this is not a fault in the code. The real problem was our boundary value: for `6011` the correct lengths are 16
and 17, so our input was in C3=b1 (correct length), not in C3=b3. We also note a minor **documentation
inconsistency**: the Javadoc of `DISCOVER_REGEX` still says `6011xx (16)`. It is a private field and this is not
a functional fault. No Jira issue about the stale comment was found, and `master` still has it.

**Correction.** To keep the pair C2=b3 × C3=b3 (with C4=b1) that PWC needs, the value was replaced by one that is
really too long: `601111111111111114` (prefix `6011`, **18** digits, correct Luhn check digit), expected `false`. The
test now passes. The test count does not change. The change is commented in the test and in
`docs/models/CreditCardValidator.md` (boundary values).

---

## DATE-1: invalid pattern throws `IllegalArgumentException` (error in our oracle)

| Field | Value |
| --- | --- |
| Method | `DateValidator.getInstance().isValid(String value, String pattern)` (inherited from `AbstractFormatValidator`) |
| Inputs | (`'2026-05-15'`, `'yyyy-MM-qq'`), BCC [7] and PWC [17]; (`'2026/05/15'`, `'yyyy-MM-qq'`), PWC [29]. Block C2=b4, "invalid pattern" |
| Expected by our test | `false` |
| Actual | `java.lang.IllegalArgumentException: Illegal pattern character 'q'`, thrown by `new SimpleDateFormat(pattern)` in `AbstractCalendarValidator.getFormat` (line 385) |

**Investigation.**
- The Javadoc of `isValid(String value, String pattern)` only describes the value: "@param pattern The pattern used
  to validate the value against", "@return true if the value is valid". It says nothing about what happens when the
  pattern itself is wrong. The pattern is a parameter chosen by the programmer, not user input.
- The class Javadoc of `DateValidator` says that it validates "using `DateFormat`" and "using a specified pattern".
  That pattern is a `java.text.SimpleDateFormat` pattern, and the documented contract of the `SimpleDateFormat`
  constructor is to throw `IllegalArgumentException` "if the given pattern is invalid". This is also the standard
  Java exception for an invalid argument.
- The old `org.apache.commons.validator.DateValidator` and `GenericValidator.isDate` behave the same way, and no
  Jira issue reports it: we searched on 2026-12-02 for `DateValidator pattern`, `Illegal pattern character` and
  `SimpleDateFormat IllegalArgumentException`, and only found VALIDATOR-221 and VALIDATOR-154, which are about other
  things.

So the spec does not promise `false` for C2=b4. Our model assumed it. The expected outcome that follows from the
documented contract is an `IllegalArgumentException`, so we classify it as an error in our oracle, not as a fault.

**Correction.** The three rows were moved, with the same inputs, to a second parameterized method
`isValidWithInvalidPattern` in `DateValidatorIspBccTest` and `DateValidatorIspPwcTest`, which uses
`assertThrows(IllegalArgumentException.class, ...)`. The number of tests per class does not change (BCC 13, PWC 29),
and both classes now pass.

The rows that combine a `null` or blank value (C1=b1, b2) with the invalid pattern (ECC [5], PWC rows for C1=b1/b2 ×
C2=b4) stay with expected `false`. A `null` or blank value is never a valid date, and the validator rejects it
before it uses the pattern (`AbstractCalendarValidator.parse`), so these combinations are only weakly specified.
This is the masking effect mentioned in the summary. The correction is commented in both tests and in
`docs/models/DateValidator.md`.
