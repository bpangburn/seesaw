/* *****************************************************************************
 * Portions created by Ernie Rael are
 * Copyright (C) 2024-2026 Ernie Rael.  All Rights Reserved.
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org.
 *
 * Contributor(s): Ernie Rael <errael@raelity.com>
 * ****************************************************************************/
package dev.visdb.seesaw.formatting;

import java.math.BigDecimal;
import java.math.BigInteger;

import static dev.visdb.seesaw.utils.JStuff.sf;

/**
 * Numeric digit-limit checks independent of the NumberField hierarchy.
 * Wrappers can use the same checks without changing their superclass.
 * This class does not modify the value or its formatter.
 */
public final class NumberDigitValidation {
  private NumberDigitValidation() {}

  /**
   * Result of a digit-limit check. A warning does not prevent a write.
   * @param value numeric value, or null for an unsupported or null value
   * @param error application limit or column integer limit violation, or null
   * @param warning column fraction limit violation, or null
   */
  public record Result(BigDecimal value, String error, String warning) {}

  /**
   * Check application limits against the displayed number and column limits
   * against the underlying value. Null limits mean no limit. Null handling
   * and nonnumeric input validation remain the caller's responsibility.
   * @param value underlying value
   * @param multiplier display multiplier (1 for ordinary numbers, 100 for percent)
   * @param integerDigits application integer digit limit
   * @param fractionDigits application fraction digit limit
   * @param columnIntegerDigits column integer digit limit
   * @param columnFractionDigits column fraction digit limit
   * @return validation result; errors take precedence over warnings
   */
  public static Result validate(Object value, int multiplier,
                                Integer integerDigits, Integer fractionDigits,
                                Integer columnIntegerDigits, Integer columnFractionDigits) {
    BigDecimal bd = toBigDecimal(value);
    if (bd == null)
      return new Result(null, null, null);
    BigDecimal shown = multiplier != 1
                       ? bd.multiply(BigDecimal.valueOf(multiplier)) : bd;
    String error = checkFit(shown, integerDigits, fractionDigits);
    if (error == null)
      error = checkFit(bd, columnIntegerDigits, null);
    String warning = error == null ? checkFit(bd, null, columnFractionDigits) : null;
    return new Result(bd, error, warning);
  }

  private static String checkFit(BigDecimal bd, Integer integerDigits,
                                 Integer fractionDigits) {
    BigDecimal stripped = bd.stripTrailingZeros();
    int fd = Math.max(0, stripped.scale());
    int id = stripped.signum() == 0 ? 0 : Math.max(0, stripped.precision() - stripped.scale());
    if (integerDigits != null && id > integerDigits)
      return sf("%d digits before the decimal point, at most %d", id, integerDigits);
    if (fractionDigits != null && fd > fractionDigits)
      return sf("%d digits after the decimal point, at most %d", fd, fractionDigits);
    return null;
  }

  private static BigDecimal toBigDecimal(Object value) {
    return switch (value) {
      case BigDecimal bd -> bd;
      case BigInteger bi -> new BigDecimal(bi);
      case Long l -> BigDecimal.valueOf(l);
      case Integer i -> BigDecimal.valueOf(i);
      case Short s -> BigDecimal.valueOf(s);
      case Byte b -> BigDecimal.valueOf(b);
      case Double d when Double.isFinite(d) -> new BigDecimal(d.toString());
      case Float f when Float.isFinite(f) -> new BigDecimal(f.toString());
      case null, default -> null;
    };
  }
}
// vi: sw=2 ts=8
