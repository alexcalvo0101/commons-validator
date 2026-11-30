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
class EmailValidatorIspPwcTest {

    private final EmailValidator validator = EmailValidator.getInstance();

    @ParameterizedTest(name = "[{index}] {2}")
    @CsvSource({
        "'john.doe@example.com', true, 'C1=b4 C2=b1 C3=b1 C4=b2'",
        "'john.doe@[192.168.0.1].', false, 'C1=b4 C2=b1 C3=b2 C4=b1'",
        "'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@[IPv6:2001:db8::1]', true, 'C1=b4 C2=b1 C3=b3 C4=b2 (local part 64)'",
        "'john.doe@example..com.', false, 'C1=b4 C2=b1 C3=b4 C4=b1'",
        "'\"john doe\"@example.com.', false, 'C1=b4 C2=b2 C3=b1 C4=b1'",
        "'\"john doe\"@[192.168.0.1]', true, 'C1=b4 C2=b2 C3=b2 C4=b2'",
        "'\"john doe\"@[IPv6:2001:db8::1].', false, 'C1=b4 C2=b2 C3=b3 C4=b1'",
        "'\"john doe\"@[256.1.1.1]', false, 'C1=b4 C2=b2 C3=b4 C4=b2'",
        "'john..doe@example.com', false, 'C1=b4 C2=b3 C3=b1 C4=b2'",
        "'john..doe@[192.168.0.1].', false, 'C1=b4 C2=b3 C3=b2 C4=b1'",
        "'john..doe@[IPv6:2001:db8::1]', false, 'C1=b4 C2=b3 C3=b3 C4=b2'",
        "'john..doe@[256.1.1.1].', false, 'C1=b4 C2=b3 C3=b4 C4=b1'",
        "'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@example.com.', false, 'C1=b4 C2=b4 C3=b1 C4=b1'",
        "'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@[192.168.0.1]', false, 'C1=b4 C2=b4 C3=b2 C4=b2'",
        "'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@[IPv6:2001:db8::1].', false, 'C1=b4 C2=b4 C3=b3 C4=b1'",
        "'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@example..com', false, 'C1=b4 C2=b4 C3=b4 C4=b2'",
        ", false, 'C1=b1 (C2-C4 N/A)'",
        "'', false, 'C1=b2 (C2-C4 N/A)'",
        "'john.doe.example.com', false, 'C1=b3 (C2-C4 N/A)'",
    })
    void isValid(final String input, final boolean expected, final String blocks) {
        assertEquals(expected, validator.isValid(input));
    }
}
