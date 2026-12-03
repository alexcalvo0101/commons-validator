# Coverage results (Phases 2 and 5)

Each folder is a JaCoCo report (`index.html`, `jacoco.csv`, `jacoco.xml`) for one configuration. The Phase 5 folders
also keep the surefire reports of the run in `surefire-reports/`, which is where the number of tests and the failing
tests come from.

| Folder | Configuration | `-Dtest=` | Tests run | Failing |
| --- | --- | --- | --- | --- |
| `E/` | Existing suite (Phase 2 baseline) | `EmailValidatorTest,InetAddressValidatorTest,CreditCardValidatorTest,IBANValidatorTest,ISBNValidatorTest,DateValidatorTest` | 512 (1 skipped) | 0 |
| `O-ECC/` | Our ECC tests | `*IspEccTest` | 37 | 1 |
| `O-BCC/` | Our BCC tests | `*IspBccTest` | 64 | 1 |
| `O-PWC/` | Our PWC tests | `*IspPwcTest` | 102 | 1 |
| `O/` | All our tests | `*Isp*Test` | 203 | 3 |
| `E+O/` | Existing + ours | the `E` list + `,*Isp*Test` | 715 (1 skipped) | 3 |

The failing tests are the three `null` rows of the InetAddressValidator ISP tests: confirmed fault INET-1 in
`docs/faults.md`.

- `results.csv`: the shared sheet (Configuration, Class, Line %, Branch %, Number of tests, Failing tests).
- `results-detail.csv`: the same rows with the raw JaCoCo counters (covered / missed lines and branches), so that
  every percentage can be checked.

## How the Phase 5 folders were produced

Run on 2026-12-02 on María's machine with the same JDK as the E baseline (Eclipse Temurin 21.0.13; the E baseline's
surefire reports show `java.version = 21.0.13`), Maven 3.10.1, Windows 11, Git Bash. The test suite of
`DateValidator` fixes `Locale` (en_US) and `TimeZone` (UTC).

```bash
export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-21.0.13.9-hotspot"
export PATH="$JAVA_HOME/bin:$PATH"

# one run per configuration (example: O-BCC)
mvn clean test -Drat.skip=true -Dtest="*IspBccTest" -Dmaven.test.failure.ignore=true jacoco:report
mkdir -p results/O-BCC && cp -r target/site/jacoco/. results/O-BCC/
cp -r target/surefire-reports results/O-BCC/surefire-reports
```

The other configurations only change `-Dtest=` and the folder, as in the table above.

- `-Dmaven.test.failure.ignore=true` lets JaCoCo write the report even though the INET-1 tests fail.
- `-Drat.skip=true` is needed, as in the Phase 2 command. The Apache RAT license check runs in the `validate` phase
  and fails on the files of `docs/` and `results/` (Markdown, and the HTML/CSS/JS of JaCoCo), which have no
  license header. All test classes, including the 18 ISP classes, do have the Apache header, so RAT reports no Java
  file.

**Reproducibility check.** Before measuring, we ran the E configuration again with the same command and compared its
`jacoco.csv` with `E/jacoco.csv`: all 81 classes had identical counters. So E, O and E+O are comparable.

## Conventions

- **Statement coverage = line coverage.** JaCoCo has no "statement" counter.
- **Coverage of a class** is the row of the *outer* class in package `org.apache.commons.validator.routines` of
  `jacoco.csv`. Inner classes (`IBANValidator.Validator`, `CreditCardValidator.CreditCardRange`, the anonymous range
  validator) have their own rows and are not added. This is the same convention as the E rows filled in Phase 2.
  `% = covered / (covered + missed)`, with 2 decimals.
- **Number of tests of a class** is the surefire `tests` attribute of the test classes of that validator in that run
  (parameterized rows count one by one).
  - For E, `-Dtest=CreditCardValidatorTest` also selects the old `org.apache.commons.validator.CreditCardValidatorTest`
    (2 tests), and the same happens with `ISBNValidatorTest` (1 test). So E has CreditCard 21 + 2 = 23 and
    ISBN 12 + 1 = 13, as in Phase 2.
  - O = ECC + BCC + PWC.
  - E+O = E + O.
- **Failing tests** = surefire `failures` + `errors`.

## Results

| Config | Class | Line % | Branch % | Tests | Failing |
| --- | --- | --- | --- | --- | --- |
| E | EmailValidator | 93.75% | 86.11% | 27 | 0 |
| E | InetAddressValidator | 90.48% | 92.39% | 8 | 0 |
| E | CreditCardValidator | 93.24% | 91.30% | 23 | 0 |
| E | IBANValidator | 93.62% | 88.89% | 433 | 0 |
| E | ISBNValidator | 100.00% | 93.75% | 13 | 0 |
| E | DateValidator | 97.22% | 50.00% | 8 | 0 |
| O-ECC | EmailValidator | 56.25% | 41.67% | 7 | 0 |
| O-ECC | InetAddressValidator | 75.00% | 63.04% | 6 | 1 |
| O-ECC | CreditCardValidator | 45.95% | 32.61% | 6 | 0 |
| O-ECC | IBANValidator | 55.32% | 44.44% | 6 | 0 |
| O-ECC | ISBNValidator | 39.39% | 25.00% | 5 | 0 |
| O-ECC | DateValidator | 19.44% | 0.00% | 7 | 0 |
| O-BCC | EmailValidator | 60.42% | 50.00% | 11 | 0 |
| O-BCC | InetAddressValidator | 80.95% | 69.57% | 12 | 1 |
| O-BCC | CreditCardValidator | 45.95% | 32.61% | 10 | 0 |
| O-BCC | IBANValidator | 57.45% | 50.00% | 10 | 0 |
| O-BCC | ISBNValidator | 39.39% | 25.00% | 8 | 0 |
| O-BCC | DateValidator | 19.44% | 0.00% | 13 | 0 |
| O-PWC | EmailValidator | 60.42% | 50.00% | 19 | 0 |
| O-PWC | InetAddressValidator | 80.95% | 69.57% | 18 | 1 |
| O-PWC | CreditCardValidator | 45.95% | 32.61% | 13 | 0 |
| O-PWC | IBANValidator | 57.45% | 47.22% | 12 | 0 |
| O-PWC | ISBNValidator | 39.39% | 25.00% | 11 | 0 |
| O-PWC | DateValidator | 19.44% | 0.00% | 29 | 0 |
| O | EmailValidator | 60.42% | 50.00% | 37 | 0 |
| O | InetAddressValidator | 83.33% | 71.74% | 36 | 3 |
| O | CreditCardValidator | 45.95% | 32.61% | 29 | 0 |
| O | IBANValidator | 57.45% | 50.00% | 28 | 0 |
| O | ISBNValidator | 39.39% | 25.00% | 24 | 0 |
| O | DateValidator | 19.44% | 0.00% | 49 | 0 |
| E+O | EmailValidator | 93.75% | 88.89% | 64 | 0 |
| E+O | InetAddressValidator | 90.48% | 92.39% | 44 | 3 |
| E+O | CreditCardValidator | 93.24% | 91.30% | 52 | 0 |
| E+O | IBANValidator | 93.62% | 88.89% | 461 | 0 |
| E+O | ISBNValidator | 100.00% | 93.75% | 37 | 0 |
| E+O | DateValidator | 97.22% | 50.00% | 57 | 0 |

Why O has low *class* coverage (each model tests only `isValid`), the coverage of the modelled method alone, and the
reason for every line that E+O leaves uncovered are in `docs/uncovered-code.md`.
