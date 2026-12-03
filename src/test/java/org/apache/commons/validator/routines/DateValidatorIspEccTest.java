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

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junitpioneer.jupiter.DefaultLocale;
import org.junitpioneer.jupiter.DefaultTimeZone;

@DefaultLocale(language = "en", country = "US")
@DefaultTimeZone("UTC")
class DateValidatorIspEccTest {

    private final DateValidator validator = DateValidator.getInstance();

    @ParameterizedTest(name = "[{index}] {3}")
    @CsvSource({
        // value, pattern, expected, blocks covered
        "'2026-05-15', 'yyyy-MM-dd', true, 'C1=b3 C2=b1 C3=b1 C4=b1'",
        "'29 Feb 2024', 'dd MMM yyyy', true, 'C1=b3 C2=b2 C3=b2 C4=b2'",
        "'2/29/1900', , false, 'C1=b3 C2=b3 C3=b3 C4=b3'",
        "'2000-13-15', 'yyyy-MM-dd', false, 'C1=b3 C2=b1 C3=b4 C4=b4'",
        ", 'yyyy-MM-qq', false, 'C1=b1 C2=b4 (C3-C4 N/A)'",
        "'', 'yyyy-MM-dd', false, 'C1=b2 C2=b1 (C3-C4 N/A)'",
        "'2026/05/15', 'yyyy-MM-dd', false, 'C1=b4 C2=b1 (C3-C4 N/A)'",
    })
    void isValid(final String value, final String pattern, final boolean expected, final String blocks) {
        assertEquals(expected, validator.isValid(value, pattern));
    }
}
