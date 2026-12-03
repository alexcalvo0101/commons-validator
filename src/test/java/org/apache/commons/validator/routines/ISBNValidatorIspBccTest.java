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

class ISBNValidatorIspBccTest {

    private final ISBNValidator validator = ISBNValidator.getInstance();

    @ParameterizedTest(name = "[{index}] {2}")
    @CsvSource({
        // input, expected, blocks covered
        "'9780306406157', true, 'base: C1=b3 C2=b1 C3=b1'",
        ", false, 'C1=b1 (C2-C3 N/A)'",
        "'0306406152', true, 'C1=b2'",
        "'9770306406158', false, 'C1=b4 (prefix 977, EAN-13 check digit correct)'",
        "'978-0-306-40615-7', true, 'C2=b2'",
        "'978--0-306-40615-7', false, 'C2=b3'",
        "'080442957X', true, 'C3=b2 (C1=b2 forced by constraint)'",
        "'9780306406158', false, 'C3=b3'",
    })
    void isValid(final String input, final boolean expected, final String blocks) {
        assertEquals(expected, validator.isValid(input));
    }
}
