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

class InetAddressValidatorIspBccTest {

    private final InetAddressValidator validator = InetAddressValidator.getInstance();

    @ParameterizedTest(name = "[{index}] {2}")
    @CsvSource({

        "'192.168.1.1', true, 'base: C1=b3 C2=b1 C3=b1 C4=b1'",
        // Expected to fail: confirmed fault INET-1 (docs/faults.md), isValid(null) throws NullPointerException.
        ", false, 'C1=b1 (C2-C4 N/A)'",
        "'localhost', false, 'C1=b2 (C2-C4 N/A)'",
        "'2001:db8:85a3:0:0:8a2e:370:7334', true, 'C1=b4'",
        "'192.168.1', false, 'C2=b2'",
        "'192.168.1.1.1', false, 'C2=b3'",
        "'2001:db8::8a2e:370:7334', true, 'C2=b4 (C1=b4 forced by constraint)'",
        "'192.168.1.a', false, 'C3=b2'",
        "'192.168.1.256', false, 'C3=b3'",
        "'192.168.01.1', false, 'C3=b4'",
        "'192.168.1.1%eth0', false, 'C4=b2'",
        "'192.168.1.1/129', false, 'C4=b3'",
    })
    void isValid(final String input, final boolean expected, final String blocks) {
        assertEquals(expected, validator.isValid(input));
    }
}
