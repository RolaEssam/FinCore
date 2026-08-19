package com.banking_system.bank.account;

import com.banking_system.bank.domain.Customer;
import com.banking_system.bank.domain.Money;
import com.banking_system.bank.exception.AccountException;
import com.banking_system.bank.exception.TransactionException;
import com.banking_system.bank.exception.ValidationException;

import java.math.BigDecimal;

public class SavingsAccount extends Account {

    public static final BigDecimal MINIMUM_BALANCE =
            new BigDecimal("500.00");

    public static final BigDecimal DEFAULT_INTEREST_RATE =
            new BigDecimal("8.5");

    private final BigDecimal minimumBalance;
    private final BigDecimal interestRate;

    public SavingsAccount(
            Customer owner,
            BigDecimal openingBalance,
            BigDecimal interestRate
    ) {

        this(
                owner,
                openingBalance,
                MINIMUM_BALANCE,
                interestRate
        );
    }

    protected SavingsAccount(
            Customer owner,
            BigDecimal openingBalance,
            BigDecimal minimumBalance,
            BigDecimal interestRate
    ) {

        super(
                owner,
                validateOpeningBalance(
                        openingBalance,
                        minimumBalance
                )
        );

        this.minimumBalance =
                Money.round(minimumBalance);

        this.interestRate =
                validateInterestRate(interestRate);
    }

    private static BigDecimal validateOpeningBalance(
            BigDecimal openingBalance,
            BigDecimal minimumBalance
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

        if (openingBalance.compareTo(minimumBalance) < 0) {
            throw new AccountException(
                    AccountException.Code.BELOW_OPENING_MINIMUM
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

    protected static BigDecimal validateInterestRate(
            BigDecimal rate
    ) {

        if (rate == null) {
            throw new ValidationException(
                    ValidationException.Code.NULL_ARGUMENT
            );
        }

        if (rate.compareTo(BigDecimal.ZERO) < 0 ||
                rate.compareTo(new BigDecimal("100")) > 0) {

            throw new ValidationException(
                    ValidationException.Code.INTEREST_RATE_OUT_OF_RANGE
            );
        }

        if (rate.scale() > Money.SCALE) {
            throw new ValidationException(
                    ValidationException.Code.AMOUNT_TOO_MANY_DECIMALS
            );
        }

        return Money.round(rate);
    }

    @Override
    public void withdraw(BigDecimal amount) {

        validateOutflowState();

        BigDecimal value =
                Money.validateTransactionAmount(amount);

        BigDecimal resultingBalance =
                getBalance().subtract(value);

        if (resultingBalance.compareTo(
                minimumBalance
        ) < 0) {

            throw new TransactionException(
                    TransactionException.Code.BELOW_MINIMUM_BALANCE
            );
        }

        decreaseBalance(value);
    }

    @Override
    public BigDecimal availableBalance() {

        return Money.round(
                getBalance().subtract(minimumBalance)
        );
    }

    @Override
    public BigDecimal monthlyFee() {
        return Money.ZERO;
    }

    @Override
    public BigDecimal monthlyInterest() {

        BigDecimal monthlyRate =
                interestRate.divide(
                        new BigDecimal("1200"),
                        10,
                        Money.ROUNDING
                );

        return Money.round(
                getBalance().multiply(monthlyRate)
        );
    }

    @Override
    public void applyInterest() {

        increaseBalance(
                monthlyInterest()
        );
    }

    public BigDecimal getMinimumBalance() {
        return minimumBalance;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }
}