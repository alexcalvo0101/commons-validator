/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.commons.validator.routines;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
        // C1=b3 C2=b4 and C1=b4 C2=b4 moved to isValidWithInvalidPattern (Phase 5 oracle correction, DATE-1).
        // C1=b1/b2 with C2=b4 stay here: a null or blank value is rejected before the pattern is used.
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
    })
    void isValid(final String value, final String pattern, final boolean expected, final String blocks) {
        assertEquals(expected, validator.isValid(value, pattern));
    }

    // Phase 5 oracle correction (docs/faults.md, DATE-1): the Javadoc of isValid(value, pattern) only defines the
    // result for the value. The pattern is a java.text.SimpleDateFormat pattern, and SimpleDateFormat documents an
    // IllegalArgumentException for an invalid pattern, so that is the expected outcome, not false.
    @ParameterizedTest(name = "[{index}] {2}")
    @CsvSource({
        // value, pattern, blocks covered
        "'2026-05-15', 'yyyy-MM-qq', 'C1=b3 C2=b4'",
        "'2026/05/15', 'yyyy-MM-qq', 'C1=b4 C2=b4'",
    })
    void isValidWithInvalidPattern(final String value, final String pattern, final String blocks) {
        assertThrows(IllegalArgumentException.class, () -> validator.isValid(value, pattern));
    }
}
