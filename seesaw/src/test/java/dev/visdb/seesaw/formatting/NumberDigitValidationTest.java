/*
 * SPDX-License-Identifier: MPL-2.0
 */
package dev.visdb.seesaw.formatting;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NumberDigitValidationTest {
  @Test
  void applicationLimitsRejectWithoutChangingValue() {
    var value = new BigDecimal("12345.678");
    var result = NumberDigitValidation.validate(value, 1, 3, 2, null, null);
    assertEquals(value, result.value());
    assertNotNull(result.error());
    assertNull(result.warning());
    assertNotNull(NumberDigitValidation.validate(value, 1, 9, 2, null, null).error());
  }

  @Test
  void columnFractionLimitWarnsButIntegerLimitRejects() {
    var value = new BigDecimal("123.456");
    var result = NumberDigitValidation.validate(value, 1, null, null, 3, 2);
    assertNull(result.error());
    assertNotNull(result.warning());
    assertEquals(value, result.value());
    result = NumberDigitValidation.validate(value, 1, null, null, 2, 2);
    assertNotNull(result.error());
    assertNull(result.warning());
  }

  @Test
  void percentLimitsUseDisplayedValueAndColumnLimitsUseUnderlyingValue() {
    var value = new BigDecimal("0.1234");
    assertNull(NumberDigitValidation.validate(value, 100, 2, 2, 0, 4).error());
    assertNotNull(NumberDigitValidation.validate(value, 100, 1, 2, 0, 4).error());
  }

  @Test
  void trailingZerosAndNullLimitsDoNotCauseErrors() {
    assertNull(NumberDigitValidation.validate(new BigDecimal("12.300"), 1, 2, 1, null, null).error());
    assertNull(NumberDigitValidation.validate(null, 1, 2, 1, null, null).error());
    assertNull(NumberDigitValidation.validate(new BigDecimal("123456789.12345"), 1,
        null, null, null, null).error());
  }
}
