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
class IBANValidatorIspBccTest {

    private final IBANValidator validator = IBANValidator.getInstance();

    @ParameterizedTest(name = "[{index}] {2}")
    @CsvSource({
        // input, expected, blocks covered
        "'ES9121000418450200051332', true, 'base: C1=b3 C2=b1 C3=b1 C4=b1'",
        ", false, 'C1=b1 (C2-C4 N/A)'",
        "'E', false, 'C1=b2 (C2-C4 N/A)'",
        "'XX9121000418450200051332', false, 'C1=b4 (C2-C4 N/A)'",
        "'ES982100041845020005133', false, 'C2=b2 (23 characters)'",
        "'ES80210004184502000513327', false, 'C2=b3 (25 characters)'",
        "'ES44210004184502000513a2', false, 'C3=b2'",
        "'ES44210004184502000513A2', false, 'C3=b3 (letter where a digit is required)'",
        "'ES9221000418450200051332', false, 'C4=b2'",
        "'ES0021000418450200051332', false, 'C4=b3'",
    })
    void isValid(final String input, final boolean expected, final String blocks) {
        assertEquals(expected, validator.isValid(input));
    }
}
