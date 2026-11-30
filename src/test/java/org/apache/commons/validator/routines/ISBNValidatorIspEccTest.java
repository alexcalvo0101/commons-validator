package org.apache.commons.validator.routines;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ISBNValidatorIspEccTest {

    private final ISBNValidator validator = ISBNValidator.getInstance();

    @ParameterizedTest(name = "[{index}] {2}")
    @CsvSource({
        // input, expected, blocks covered
        "'9780306406157', true, 'C1=b3 C2=b1 C3=b1'",
        "'0-8044-2957-X', true, 'C1=b2 C2=b2 C3=b2'",
        "'978--0-306-40615-8', false, 'C1=b3 C2=b3 C3=b3'",
        ", false, 'C1=b1 (C2-C3 N/A)'",
        "'', false, 'C1=b4 (C2-C3 N/A)'",
    })
    void isValid(final String input, final boolean expected, final String blocks) {
        assertEquals(expected, validator.isValid(input));
    }
}
