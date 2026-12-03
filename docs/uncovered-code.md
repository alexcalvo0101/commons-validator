# Code not covered by E+O (Phase 5, report section 3.3)

Source: `results/E+O/index.html` → `org.apache.commons.validator.routines` → each class (red = line not executed,
yellow = only some branches taken). The same data was read from `results/E+O/jacoco.xml` so that no line is missed.
Line numbers are those of `src/main/java/org/apache/commons/validator/routines/<Class>.java` in release 1.11.0, the
same ones that the JaCoCo HTML shows.

Owners: Alex (EmailValidator, InetAddressValidator, CreditCardValidator), María (IBANValidator, ISBNValidator, DateValidator).

Each uncovered piece gets one of these reasons. The first three follow the categories of the plan; the third one
is split in two:

| Code | Reason |
| --- | --- |
| **UNR** | Unreachable through the public API: defensive code that the earlier checks make impossible |
| **PLAT** | Depends on the platform or the locale |
| **OUT** | Behaviour our model did not consider because it is **outside the method we modelled**: another method, constructor or a non-default configuration. Our models only test `isValid` on the default instance |
| **GAP** | Behaviour our model did not consider **inside the method we modelled**: reachable from `isValid`, but no block of our model produces it |

## Summary

Class coverage (outer class row of `jacoco.csv`, as in `results/results.csv`):

| Class | E line / branch | O line / branch | E+O line / branch | Missed in E+O | UNR | PLAT | OUT | GAP |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| EmailValidator | 93.75% / 86.11% | 60.42% / 50.00% | 93.75% / 88.89% | 3 lines, 4 branches | 1 | 0 | 3 | 0 |
| InetAddressValidator | 90.48% / 92.39% | 83.33% / 71.74% | 90.48% / 92.39% | 8 lines, 7 branches | 6 | 0 | 0 | 2 |
| CreditCardValidator | 93.24% / 91.30% | 45.95% / 32.61% | 93.24% / 91.30% | 5 lines, 4 branches | 0 | 0 | 6 | 0 |
| IBANValidator | 93.62% / 88.89% | 57.45% / 50.00% | 93.62% / 88.89% | 3 lines, 4 branches | 0 | 0 | 2 | 0 |
| ISBNValidator | 100.00% / 93.75% | 39.39% / 25.00% | 100.00% / 93.75% | 0 lines, 1 branch | 0 | 0 | 1 | 0 |
| DateValidator | 97.22% / 50.00% | 19.44% / 0.00% | 97.22% / 50.00% | 1 line, 1 branch | 0 | 0 | 1 | 0 |

"Missed in E+O" counts the outer class row only, as `results.csv` does. The UNR / PLAT / OUT / GAP columns count
uncovered *places* (rows of the tables below), not lines. They include the inner classes of the same source file
(the anonymous range validator of `CreditCardValidator`, `IBANValidator.Validator`), but not the superclasses of
`DateValidator`, which have their own table.

**Main observations**
- Everything that E+O leaves uncovered in the six classes is either unreachable (UNR) or outside `isValid` on the
  default instance (OUT). The only exceptions are two gaps of our model in `InetAddressValidator`. No uncovered code
  depends on the platform or the locale. The `DateValidator` tests fix `Locale` (en_US) and `TimeZone` (UTC), and
  E reproduced exactly with the same JDK (see `results/README.md`).
- O alone has much lower class coverage than E because each model tests one method (`isValid`) of a class with many
  methods (`validate`, `format`, `compareDates`, `setValidator`, factories, constructors...). E tests the whole API.
  `DateValidator` is the extreme case. `isValid(String, String)` is not even declared in `DateValidator`: it is
  inherited from `AbstractFormatValidator`, and the parsing happens in `AbstractCalendarValidator`. So O only executes
  the `DateValidator` constructor, `getInstance` and `processParsedValue` (19.44% of lines, 0 of 2 branches).
- E+O is higher than E only in `EmailValidator` (branch 86.11% → 88.89%). Our `null` test (C1=b1) takes the
  `email == null` branch of line 180, which no test of E takes. In the other five classes O adds nothing at class
  level.

### Supplementary: coverage of the method we modelled

Lines / branches of `isValid` and the methods it calls in its own class hierarchy. This measures what the models
target. For `DateValidator` the methods are in `AbstractFormatValidator` and `AbstractCalendarValidator`. Computed from
the `jacoco.xml` of each configuration.

| Class | Methods counted | E | O-ECC | O-BCC | O-PWC | O | E+O |
| --- | --- | --- | --- | --- | --- | --- | --- |
| EmailValidator | `isValid`, `isValidUser`, `isValidDomain` | 100.0% / 84.6% | 83.3% / 57.7% | 94.4% / 69.2% | 94.4% / 69.2% | 94.4% / 69.2% | 100.0% / 88.5% |
| InetAddressValidator | `isValid`, `isValidInet4Address`, `isValidInet6Address` | 89.6% / 92.4% | 72.7% / 63.0% | 79.2% / 69.6% | 79.2% / 69.6% | 81.8% / 71.7% | 89.6% / 92.4% |
| CreditCardValidator | `isValid` | 100.0% / 100.0% | 100.0% / 100.0% | 100.0% / 100.0% | 100.0% / 100.0% | 100.0% / 100.0% | 100.0% / 100.0% |
| IBANValidator | `isValid`, `validate`, `getValidator` | 100.0% / 100.0% | 92.3% / 85.7% | 100.0% / 100.0% | 100.0% / 92.9% | 100.0% / 100.0% | 100.0% / 100.0% |
| ISBNValidator | `isValid`, `isValidISBN10`, `isValidISBN13` | 100.0% / 100.0% | 100.0% / 100.0% | 100.0% / 100.0% | 100.0% / 100.0% | 100.0% / 100.0% | 100.0% / 100.0% |
| DateValidator | `AbstractFormatValidator.isValid(String,String)`, `AbstractFormatValidator.parse(String,Format)`, `AbstractCalendarValidator.isValid(String,String,Locale)`, `.parse(String,String,Locale,TimeZone)`, `.getFormat(String,Locale)`, `.getFormat(Locale)`, `DateValidator.processParsedValue` | 82.9% / 66.7% | 75.6% / 61.1% | 75.6% / 61.1% | 75.6% / 61.1% | 75.6% / 61.1% | 85.4% / 72.2% |

In `DateValidator`, E+O is better than E on the modelled method. Our `null` and blank values (C1=b1, b2) take the
`value == null` and `isBlankOrNull` branches of `AbstractCalendarValidator.parse` (lines 418–421), which
`DateValidatorTest` never takes.

---

## EmailValidator (Alex)

| Line(s) | Colour | Code | Reason | Type |
| --- | --- | --- | --- | --- |
| 111–112 | yellow / red | `if (allowTld) { return EMAIL_VALIDATOR_WITH_LOCAL_WITH_TLD; }` in `getInstance(boolean, boolean)` | Nobody asks for the instance with `allowLocal = true` and `allowTld = true`. Our model uses `getInstance()` | OUT |
| 138–139 | red | `protected EmailValidator(boolean allowLocal)` | Protected constructor meant for subclasses. Neither suite subclasses the validator | OUT |
| 210 | yellow (2 of 6 branches missed) | `return domainValidator.isValid(domain) \|\| !domain.startsWith(".") && domainValidator.isValidTld(domain);` | Only runs when `allowTld = true`. `getInstance()` has `allowTld = false`, so our tests never reach it, and E does not take every combination | OUT |
| 223 | yellow (1 of 4 branches missed) | `if (user == null \|\| user.length() > MAX_USERNAME_LEN)` | `user == null` is never true from `isValid`: the user part is group 1 of `^(.+)@(\S+)$`, which always exists when the regex matches. Only a subclass calling `isValidUser(null)` could reach it. (`length() > 64` is covered by C2=b4.) | UNR |

## InetAddressValidator (Alex)

| Line(s) | Colour | Code | Reason | Type |
| --- | --- | --- | --- | --- |
| 111–112 | yellow / red | `if (GenericValidator.isBlankOrNull(ipSegment)) return false;` | Every IPv4 group comes from `(\d{1,3})`, so it is never blank | UNR |
| 117–118 | red | `catch (NumberFormatException e) { return false; }` (IPv4) | `Integer.parseInt` of 1–3 ASCII digits cannot fail. `\d` in Java regex only matches `0-9` | UNR |
| 138–139 | yellow / red | `if (parts.length > 2) return false; // can only have one prefix specifier` | An address with two prefixes, for example `2001:db8::1/64/64`, is rejected here. Our C4 (suffix) only has none / valid / out of range (`/129`); "more than one prefix" was not considered. E does not test it either | GAP |
| 146 | yellow (1 of 4 branches missed) | `if (bits < 0 \|\| bits > MAX_BYTE)` | `bits < 0` is impossible: the prefix already matched `\d{1,3}` | UNR |
| 174 | yellow (1 of 4 branches missed) | `else if (startsWithCompressed && !octetList.isEmpty())` | When an address starts with `::` but does not end with `::`, `split(":")` always gives at least one element, and `::` alone goes to the previous branch. So the list is never empty here | UNR |
| 188–189 | yellow / red | `if (emptyOctets > 1) return false;` | Reachable only with two consecutive whitespace-only groups (`1: : :4:5:6:7:8`). Our C3 "invalid character" block used `g`, never a space. Analysing this line revealed fault **INET-2**: a *single* whitespace group is accepted (`1: :3:4:5:6:7:8` → `true`). See `docs/faults.md` | GAP |
| 216–217 | red | `catch (NumberFormatException e) { return false; }` (IPv6) | Lines 201–212 already ensure 1–4 ASCII hexadecimal digits, so `parseInt(octet, 16)` cannot fail | UNR |
| 219–220 | yellow / red | `if (octetInt < 0 \|\| octetInt > MAX_UNSIGNED_SHORT) return false;` | 1–4 hexadecimal digits are always in `0..0xffff` | UNR |

## CreditCardValidator (Alex)

Outer class (the row counted in `results.csv`):

| Line(s) | Colour | Code | Reason | Type |
| --- | --- | --- | --- | --- |
| 355 | red | `genericCreditCardValidator(int length)` | Factory method that neither suite calls | OUT |
| 423–424, 426–427 | yellow / red | `throw new IllegalArgumentException("Card validators are missing" / "Card ranges are missing")` in `CreditCardValidator(CodeValidator[], CreditCardRange[])` | Constructor called with `null` arrays. Our model only uses the default constructor | OUT |
| 440–441 | yellow / red | `throw new IllegalArgumentException("Card ranges are missing")` in `CreditCardValidator(CreditCardRange[])` | Same: constructor argument `null` | OUT |
| 470–471 | yellow / red | `cardTypes.add(MASTERCARD_VALIDATOR_PRE_OCT2016)` | Deprecated option `MASTERCARD_PRE_OCT2016`, which nobody enables | OUT |

Anonymous range validator created by `createRangeValidator` (its own row in `jacoco.csv`, but red in the same HTML page):

| Line(s) | Colour | Code | Reason | Type |
| --- | --- | --- | --- | --- |
| 302, 307 | red | overridden `isValid(String)` and `match(String)` of the anonymous `RegexValidator` | `CodeValidator.validate` only calls `regexValidator.validate(...)` (`CodeValidator.java:242`), so these two overrides are only reached by calling `getRegexValidator()` directly | OUT |
| 313 | yellow (1 of 2 branches missed) | `if (super.match(value) != null)` | A non-numeric value given to a validator built from `CreditCardRange`s. Our model does not use ranges | OUT |

Everything left in `CreditCardValidator` is outside `isValid(String)` on the default instance. Suite O alone covers
100% of the lines and branches of `isValid`.

## IBANValidator (María)

| Line(s) | Colour | Code | Reason | Type |
| --- | --- | --- | --- | --- |
| 377, 386, 397–398, 401, 406–407 | yellow / red | `setValidator(String, int, String)` and `setValidator(Validator)`: remove a format (`length < 0`), install a new one, `IllegalStateException` for the singleton, and the replacement of `otherCountryCodes` | Registering custom IBAN formats on a non-singleton instance. This is another method; our model only calls `isValid` on `getInstance()` | OUT |
| 110 (inner class `IBANValidator.Validator`, its own row in `jacoco.csv`) | yellow (2 of 8 branches missed) | country-code check of `new Validator(...)`: exactly 2 upper-case letters | Only reached when a custom format is created with a bad country code. Not part of `isValid` | OUT |

`isValid` → `validate` → `getValidator` is covered 100% (lines and branches) by suite O alone.

## ISBNValidator (María)

| Line(s) | Colour | Code | Reason | Type |
| --- | --- | --- | --- | --- |
| 127 | yellow (1 of 2 branches missed) | `return convert ? ISBN_VALIDATOR : ISBN_VALIDATOR_NO_CONVERT;` in `getInstance(boolean)` | Only one of the two instances is requested through this factory. Our model uses `getInstance()` | OUT |

Line coverage is already 100% in E and in E+O. `isValid`, `isValidISBN10` and `isValidISBN13` are 100% covered by
every O configuration, even ECC with 5 tests.

## DateValidator (María)

In the `DateValidator` class:

| Line(s) | Colour | Code | Reason | Type |
| --- | --- | --- | --- | --- |
| 222, 225 | yellow / red | `if (timeZone != null) ... else calendar = Calendar.getInstance();` in `getCalendar` | Used by `compareDates/Weeks/Months/Quarters/Years` with `timeZone == null`. These are other methods, and E always passes a time zone | OUT |

Since the method we modelled lives in the superclasses, here is what remains uncovered by E+O inside the Date
methods of `AbstractCalendarValidator` and `AbstractFormatValidator` (these classes are not in `results.csv`):

| Class: line(s) | Colour | Code | Reason | Type |
| --- | --- | --- | --- | --- |
| `AbstractCalendarValidator`: 345–355 | yellow / red | `getDateTimeInstance(...)` / `getTimeInstance(...)` when `timeStyle >= 0` | Formats for time and date-time validators. `DateValidator` always passes `timeStyle = -1` | UNR (for `DateValidator`) |
| `AbstractCalendarValidator`: 358 | yellow (1 of 2) | `dateStyle >= 0 ? dateStyle : DateFormat.SHORT` | Only `new DateValidator(strict, negativeStyle)` reaches the `SHORT` fallback. `getInstance()` uses `SHORT` | OUT |
| `AbstractFormatValidator`: 181 | yellow (1 of 6) | `... \|\| isStrict() && pos.getIndex() < value.length()` | `isStrict() == false` only exists in a non-strict instance (`new DateValidator(false, ...)`). `getInstance()` is strict | OUT |
| `AbstractFormatValidator`: 184 | yellow (1 of 2) | `if (parsedValue != null)` | `DateFormat.parseObject` only returns `null` together with an error index, which line 181 has already rejected | UNR |

Locale note: with `pattern == null` (C2=b3) the format is the default `SHORT` format of the default `Locale`
(`M/d/yy` for en_US), so the expected values of those rows are only valid with the `@DefaultLocale("en", "US")` that
our tests set. With it, nothing that remains uncovered depends on the platform or the locale.
