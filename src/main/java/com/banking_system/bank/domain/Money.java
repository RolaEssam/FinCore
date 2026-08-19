package com.banking_system.bank.domain;

import com.banking_system.bank.exception.ValidationException;
import com.banking_system.bank.exception.ValidationException.Code;

import java.math.BigDecimal;
import java.math.RoundingMode;


public final class Money {

    public static final int SCALE = 2;
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    public static final BigDecimal MINIMUM_TRANSACTION = new BigDecimal("0.01");
    public static final BigDecimal MAXIMUM_TRANSACTION = new BigDecimal("500000.00");
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE, ROUNDING);

    private Money() {
    }

    public static BigDecimal round(BigDecimal value) {
        return value.setScale(SCALE, ROUNDING);
    }

    public static boolean equalValue(BigDecimal a, BigDecimal b) {
        return a.compareTo(b) == 0;
    }

    public static boolean isLessThan(BigDecimal a, BigDecimal b) {
        return a.compareTo(b) < 0;
    }

    public static boolean isGreaterThan(BigDecimal a, BigDecimal b) {
        return a.compareTo(b) > 0;
    }


    public static BigDecimal validateTransactionAmount(BigDecimal amount) {
        if (amount == null) {
            throw new ValidationException(Code.AMOUNT_NULL);
        }
        if (amount.signum() <= 0) {
            throw new ValidationException(Code.AMOUNT_NOT_POSITIVE);
        }
        // stripTrailingZeros so "0.010" (a padded 0.01) isn't mistaken for
        // 3 decimal places of real precision.
        BigDecimal stripped = amount.stripTrailingZeros();
        if (stripped.scale() > SCALE) {
            throw new ValidationException(Code.AMOUNT_TOO_MANY_DECIMALS);
        }
        if (isLessThan(amount, MINIMUM_TRANSACTION)) {
            throw new ValidationException(Code.AMOUNT_BELOW_MINIMUM);
        }
        if (isGreaterThan(amount, MAXIMUM_TRANSACTION)) {
            throw new ValidationException(Code.AMOUNT_ABOVE_MAXIMUM);
        }
        return amount.setScale(SCALE, ROUNDING);
    }

    public static void requireNonNull(Object value) {
        if (value == null) {
            throw new ValidationException(Code.NULL_ARGUMENT);
        }
    }

    public static void requireNonBlank(String value) {
        requireNonNull(value);
        if (value.isBlank()) {
            throw new ValidationException(Code.BLANK_FIELD);
        }
    }
}