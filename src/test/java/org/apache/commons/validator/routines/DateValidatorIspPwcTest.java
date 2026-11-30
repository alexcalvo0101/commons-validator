package org.apache.commons.validator.routines;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junitpioneer.jupiter.DefaultLocale;
import org.junitpioneer.jupiter.DefaultTimeZone;

@DefaultLocale(language = "en", country = "US")
@DefaultTimeZone("UTC")
class DateValidatorIspPwcTest {

    private final DateValidator validator = DateValidator.getInstance();

    @ParameterizedTest(name = "[{index}] {3}")
    @CsvSource({
        // value, pattern, expected, blocks covered
        // Part 1: C3 x C4
        "'2026-05-15', 'yyyy-MM-dd', true, 'C1=b3 C2=b1 C3=b1 C4=b1'",
        "'15 May 2024', 'dd MMM yyyy', true, 'C1=b3 C2=b2 C3=b1 C4=b2'",
        "'5/15/1900', , true, 'C1=b3 C2=b3 C3=b1 C4=b3'",
        "'2000-05-15', 'yyyy-MM-dd', true, 'C1=b3 C2=b1 C3=b1 C4=b4'",
        "'28 Feb 2026', 'dd MMM yyyy', true, 'C1=b3 C2=b2 C3=b2 C4=b1'",
        "'2/29/24', , true, 'C1=b3 C2=b3 C3=b2 C4=b2'",
        "'1900-02-28', 'yyyy-MM-dd', true, 'C1=b3 C2=b1 C3=b2 C4=b3'",
        "'29 Feb 2000', 'dd MMM yyyy', true, 'C1=b3 C2=b2 C3=b2 C4=b4'",
        "'2/29/26', , false, 'C1=b3 C2=b3 C3=b3 C4=b1'",
        "'2024-02-30', 'yyyy-MM-dd', false, 'C1=b3 C2=b1 C3=b3 C4=b2'",
        "'29 Feb 1900', 'dd MMM yyyy', false, 'C1=b3 C2=b2 C3=b3 C4=b3'",
        "'2/30/00', , false, 'C1=b3 C2=b3 C3=b3 C4=b4'",
        "'2026-13-15', 'yyyy-MM-dd', false, 'C1=b3 C2=b1 C3=b4 C4=b1'",
        "'32 May 2024', 'dd MMM yyyy', false, 'C1=b3 C2=b2 C3=b4 C4=b2'",
        "'13/15/1900', , false, 'C1=b3 C2=b3 C3=b4 C4=b3'",
        "'2000-13-15', 'yyyy-MM-dd', false, 'C1=b3 C2=b1 C3=b4 C4=b4'",
        // Part 2: remaining C1 x C2 pairs (C3-C4 N/A)
        "'2026-05-15', 'yyyy-MM-qq', false, 'C1=b3 C2=b4'",
        ", 'yyyy-MM-dd', false, 'C1=b1 C2=b1'",
        ", 'dd MMM yyyy', false, 'C1=b1 C2=b2'",
        ", , false, 'C1=b1 C2=b3'",
        ", 'yyyy-MM-qq', false, 'C1=b1 C2=b4'",
        "'', 'yyyy-MM-dd', false, 'C1=b2 C2=b1'",
        "'   ', 'dd MMM yyyy', false, 'C1=b2 C2=b2'",
        "'', , false, 'C1=b2 C2=b3'",
        "'   ', 'yyyy-MM-qq', false, 'C1=b2 C2=b4'",
        "'2026/05/15', 'yyyy-MM-dd', false, 'C1=b4 C2=b1'",
        "'15-May-2026', 'dd MMM yyyy', false, 'C1=b4 C2=b2'",
        "'2026-05-15', , false, 'C1=b4 C2=b3'",
        "'2026/05/15', 'yyyy-MM-qq', false, 'C1=b4 C2=b4'",
    })
    void isValid(final String value, final String pattern, final boolean expected, final String blocks) {
        assertEquals(expected, validator.isValid(value, pattern));
    }
}
