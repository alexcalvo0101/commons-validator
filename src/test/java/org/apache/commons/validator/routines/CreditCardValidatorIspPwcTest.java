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


class CreditCardValidatorIspPwcTest {

    private final CreditCardValidator validator = new CreditCardValidator();

    @ParameterizedTest(name = "[{index}] {2}")
    @CsvSource({



        "'4222222222222', true, 'C1=b3 C2=b1 C3=b1 C4=b1 (Visa, 13 digits)'",
        "'4111-1111-1118', false, 'C1=b4 C2=b1 C3=b2 C4=b2 (Visa, 12 digits)'",
        "'41111111111111114', false, 'C1=b3 C2=b1 C3=b3 C4=b2'",
        "'2221 0000 0000 0000', false, 'C1=b4 C2=b2 C3=b1 C4=b2'",
        "'555555555555442', false, 'C1=b3 C2=b2 C3=b2 C4=b1'",
        "'5555-5555-5555-44440', false, 'C1=b4 C2=b2 C3=b3 C4=b1'",
        "'6011111111111118', false, 'C1=b3 C2=b3 C3=b1 C4=b2'",
        "'3782 822463 1003', false, 'C1=b4 C2=b3 C3=b2 C4=b1'",
        // Phase 5 oracle correction (docs/faults.md, CC-1): Discover 6011 accepts 16 and 17 digits
        // (VALIDATOR-403), so the old 17-digit value '60111111111111113' was in C3=b1, not C3=b3.
        "'601111111111111114', false, 'C1=b3 C2=b3 C3=b3 C4=b1 (Discover 6011, 18 digits)'",
        "'3530111333300001', false, 'C1=b3 C2=b4 C4=b2 (C3 N/A)'",
        "'3530-1113-3330-0000', false, 'C1=b4 C2=b4 C4=b1 (C3 N/A)'",
        ", false, 'C1=b1 (C2-C4 N/A)'",
        "'', false, 'C1=b2 (C2-C4 N/A)'",
    })
    void isValid(final String input, final boolean expected, final String blocks) {
        assertEquals(expected, validator.isValid(input));
    }
}
