package com.banking_system.bank.account;

import com.banking_system.bank.domain.Customer;
import com.banking_system.bank.domain.Money;
import com.banking_system.bank.exception.TransactionException;
import com.banking_system.bank.exception.ValidationException;

import java.math.BigDecimal;

public final class CurrentAccount extends Account {

    public static final BigDecimal DEFAULT_OVERDRAFT_LIMIT =
            new BigDecimal("5000.00");

    public static final BigDecimal MONTHLY_FEE =
            new BigDecimal("25.00");

    private final BigDecimal overdraftLimit;

    public CurrentAccount(
            Customer owner,
            BigDecimal openingBalance,
            BigDecimal overdraftLimit
    ) {

        super(
                owner,
                validateOpeningBalance(openingBalance)
        );

        this.overdraftLimit = validateLimit(overdraftLimit);
    }

    private static BigDecimal validateOpeningBalance(
            BigDecimal openingBalance
    ) {

        if (openingBalance == null) {
            throw new ValidationException(
                    ValidationException.Code.AMOUNT_NULL
            );
        }

        if (openingBalance.signum() < 0) {
            throw new ValidationException(
                    ValidationException.Code.AMOUNT_NOT_POSITIVE
            );
        }

        if (openingBalance.scale() > Money.SCALE) {
            throw new ValidationException(
                    ValidationException.Code.AMOUNT_TOO_MANY_DECIMALS
            );
        }

        if (openingBalance.compareTo(
                Money.MAXIMUM_TRANSACTION
        ) > 0) {

            throw new ValidationException(
                    ValidationException.Code.AMOUNT_ABOVE_MAXIMUM
            );
        }

        return Money.round(openingBalance);
    }

    private static BigDecimal validateLimit(
            BigDecimal limit
    ) {

        if (limit == null) {
            throw new ValidationException(
                    ValidationException.Code.NULL_ARGUMENT
            );
        }

        if (limit.signum() < 0) {
            throw new ValidationException(
                    ValidationException.Code.LIMIT_NEGATIVE
            );
        }

        if (limit.scale() > Money.SCALE) {
            throw new ValidationException(
                    ValidationException.Code.AMOUNT_TOO_MANY_DECIMALS
            );
        }

        return Money.round(limit);
    }

    @Override
    public void withdraw(BigDecimal amount) {

        validateOutflowState();

        BigDecimal value =
                Money.validateTransactionAmount(amount);

        BigDecimal maximumWithdrawal =
                getBalance().add(overdraftLimit);

        if (value.compareTo(maximumWithdrawal) > 0) {

            throw new TransactionException(
                    TransactionException.Code.OVERDRAFT_EXCEEDED
            );
        }

        decreaseBalance(value);
    }

    @Override
    public BigDecimal availableBalance() {

        return Money.round(
                getBalance().add(overdraftLimit)
        );
    }

    @Override
    public BigDecimal monthlyFee() {
        return Money.round(MONTHLY_FEE);
    }

    @Override
    public BigDecimal monthlyInterest() {
        return Money.ZERO;
    }

    @Override
    public void applyInterest() {
        // Current accounts do not earn interest.
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }
}