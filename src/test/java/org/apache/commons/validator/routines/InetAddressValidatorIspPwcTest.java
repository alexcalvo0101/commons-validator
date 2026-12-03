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


class InetAddressValidatorIspPwcTest {

    private final InetAddressValidator validator = InetAddressValidator.getInstance();

    @ParameterizedTest(name = "[{index}] {2}")
    @CsvSource({

        "'192.168.1.1', true, 'C1=b3 C2=b1 C3=b1 C4=b1'",
        "'2001:db8:85a3:0:0:8a2e:370:733g%eth0', false, 'C1=b4 C2=b1 C3=b2 C4=b2'",
        "'192.168.1.256/129', false, 'C1=b3 C2=b1 C3=b3 C4=b3'",
        "'2001:0db8:85a3:0:0:8a2e:370:7334', true, 'C1=b4 C2=b1 C3=b4 C4=b1'",
        "'2001:db8:85a3:0:0:8a2e:370%eth0', false, 'C1=b4 C2=b2 C3=b1 C4=b2'",
        "'192.168.a/129', false, 'C1=b3 C2=b2 C3=b2 C4=b3'",
        "'2001:db8:85a3:0:0:8a2e:37000', false, 'C1=b4 C2=b2 C3=b3 C4=b1'",
        "'192.168.01%eth0', false, 'C1=b3 C2=b2 C3=b4 C4=b2'",
        "'192.168.1.1.1/129', false, 'C1=b3 C2=b3 C3=b1 C4=b3'",
        "'2001:db8:85a3:0:0:8a2e:370:7334:g', false, 'C1=b4 C2=b3 C3=b2 C4=b1'",
        "'192.168.1.1.256%eth0', false, 'C1=b3 C2=b3 C3=b3 C4=b2'",
        "'2001:0db8:85a3:0:0:8a2e:370:7334:1/129', false, 'C1=b4 C2=b3 C3=b4 C4=b3'",
        "'2001:db8::8a2e:370:7334', true, 'C1=b4 C2=b4 C3=b1 C4=b1'",
        "'2001:db8::8a2e:370:733g%eth0', false, 'C1=b4 C2=b4 C3=b2 C4=b2'",
        "'2001:db8::8a2e:370:73345/129', false, 'C1=b4 C2=b4 C3=b3 C4=b3'",
        "'2001:0db8::8a2e:370:7334%eth0', true, 'C1=b4 C2=b4 C3=b4 C4=b2'",
        // Expected to fail: confirmed fault INET-1 (docs/faults.md), isValid(null) throws NullPointerException.
        ", false, 'C1=b1 (C2-C4 N/A)'",
        "'', false, 'C1=b2 (C2-C4 N/A)'",
    })
    void isValid(final String input, final boolean expected, final String blocks) {
        assertEquals(expected, validator.isValid(input));
    }
}
