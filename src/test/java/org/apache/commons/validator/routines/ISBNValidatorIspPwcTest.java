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

class ISBNValidatorIspPwcTest {

    private final ISBNValidator validator = ISBNValidator.getInstance();

    @ParameterizedTest(name = "[{index}] {2}")
    @CsvSource({
        // input, expected, blocks covered
        "'9791090636071', true, 'C1=b3 C2=b1 C3=b1 (prefix 979)'",
        "'080442957X', true, 'C1=b2 C2=b1 C3=b2'",
        "'0306406153', false, 'C1=b2 C2=b1 C3=b3'",
        "'0-306-40615-2', true, 'C1=b2 C2=b2 C3=b1'",
        "'0 8044 2957 X', true, 'C1=b2 C2=b2 C3=b2'",
        "'979-10-90636-07-2', false, 'C1=b3 C2=b2 C3=b3'",
        "'978.0.306.40615.7', false, 'C1=b3 C2=b3 C3=b1'",
        "'0--8044-2957-X', false, 'C1=b2 C2=b3 C3=b2'",
        "'978--0-306-40615-8', false, 'C1=b3 C2=b3 C3=b3'",
        ", false, 'C1=b1 (C2-C3 N/A)'",
        "'978030640615', false, 'C1=b4 (12 digits, C2-C3 N/A)'",
    })
    void isValid(final String input, final boolean expected, final String blocks) {
        assertEquals(expected, validator.isValid(input));
    }
}
