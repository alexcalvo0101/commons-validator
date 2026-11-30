package org.apache.commons.validator.routines;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junitpioneer.jupiter.DefaultLocale;
import org.junitpioneer.jupiter.DefaultTimeZone;

@DefaultLocale(language = "en", country = "US")
@DefaultTimeZone("UTC")
class DateValidatorIspBccTest {

    private final DateValidator validator = DateValidator.getInstance();

    @ParameterizedTest(name = "[{index}] {3}")
    @CsvSource({
        // value, pattern, expected, blocks covered
        "'2026-05-15', 'yyyy-MM-dd', true, 'base: C1=b3 C2=b1 C3=b1 C4=b1'",
        ", 'yyyy-MM-dd', false, 'C1=b1 (C3-C4 N/A)'",
        "'   ', 'yyyy-MM-dd', false, 'C1=b2 (C3-C4 N/A)'",
        "'2026/05/15', 'yyyy-MM-dd', false, 'C1=b4 (C3-C4 N/A)'",
        "'15 May 2026', 'dd MMM yyyy', true, 'C2=b2'",
        "'5/15/26', , true, 'C2=b3'",
        "'2026-05-15', 'yyyy-MM-qq', false, 'C2=b4 (C3-C4 N/A)'",
        "'2026-02-28', 'yyyy-MM-dd', true, 'C3=b2'",
        "'2026-02-29', 'yyyy-MM-dd', false, 'C3=b3'",
        "'2026-05-32', 'yyyy-MM-dd', false, 'C3=b4'",
        "'2024-05-15', 'yyyy-MM-dd', true, 'C4=b2'",
        "'1900-05-15', 'yyyy-MM-dd', true, 'C4=b3'",
        "'2000-05-15', 'yyyy-MM-dd', true, 'C4=b4'",
    })
    void isValid(final String value, final String pattern, final boolean expected, final String blocks) {
        assertEquals(expected, validator.isValid(value, pattern));
    }
}
