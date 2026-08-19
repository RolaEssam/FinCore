package com.banking_system.bank.account;

import com.banking_system.bank.domain.Customer;
import com.banking_system.bank.domain.Money;
import com.banking_system.bank.exception.AccountException;
import com.banking_system.bank.exception.TransactionException;
import com.banking_system.bank.exception.ValidationException;

import java.math.BigDecimal;

public final class CreditCardAccount extends Account {

    public static final BigDecimal DEFAULT_INTEREST_RATE =
            new BigDecimal("24.00");

    private static final BigDecimal FEE_RATE =
            new BigDecimal("0.03");

    private static final BigDecimal MINIMUM_FEE =
            new BigDecimal("50.00");

    private final BigDecimal creditLimit;
    private final BigDecimal interestRate;

    private BigDecimal amountOwed;

    public CreditCardAccount(
            Customer owner,
            BigDecimal creditLimit,
            BigDecimal interestRate
    ) {

        super(owner, Money.ZERO);

        this.creditLimit =
                validateCreditLimit(creditLimit);

        this.interestRate =
                validateInterestRate(interestRate);

        this.amountOwed = Money.ZERO;
    }

    private static BigDecimal validateCreditLimit(
            BigDecimal limit
    ) {

        if (limit == null) {
            throw new ValidationException(
                    ValidationException.Code.NULL_ARGUMENT
            );
        }

        if (limit.signum() <= 0) {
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

    private static BigDecimal validateInterestRate(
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

        return Money.round(rate);
    }

    /*
     * For a credit card, deposit means REPAYMENT.
     */
    @Override
    public void deposit(BigDecimal amount) {

        validateMoneyOperationState(true);

        BigDecimal value =
                Money.validateTransactionAmount(amount);

        if (value.compareTo(amountOwed) > 0) {

            throw new TransactionException(
                    TransactionException.Code.REPAYMENT_EXCEEDS_OWED
            );
        }

        amountOwed =
                Money.round(
                        amountOwed.subtract(value)
                );
    }

    /*
     * For a credit card, withdraw means CASH ADVANCE.
     */
    @Override
    public void withdraw(BigDecimal amount) {

        validateOutflowState();

        BigDecimal value =
                Money.validateTransactionAmount(amount);

        BigDecimal fee =
                calculateAdvanceFee(value);

        BigDecimal total =
                Money.round(value.add(fee));

        if (total.compareTo(
                availableBalance()
        ) > 0) {

            throw new TransactionException(
                    TransactionException.Code.CREDIT_EXCEEDED
            );
        }

        amountOwed =
                Money.round(
                        amountOwed.add(total)
                );
    }

    @Override
    public BigDecimal availableBalance() {

        return Money.round(
                creditLimit.subtract(amountOwed)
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
                amountOwed.multiply(monthlyRate)
        );
    }

    @Override
    public void applyInterest() {

        amountOwed =
                Money.round(
                        amountOwed.add(
                                monthlyInterest()
                        )
                );
    }

    @Override
    protected void validateCloseState() {

        if (amountOwed.signum() > 0) {

            throw new AccountException(
                    AccountException.Code.OUTSTANDING_DEBT
            );
        }
    }

    public BigDecimal calculateAdvanceFee(
            BigDecimal amount
    ) {

        BigDecimal percentageFee =
                Money.round(
                        amount.multiply(FEE_RATE)
                );

        return percentageFee.compareTo(
                MINIMUM_FEE
        ) < 0
                ? MINIMUM_FEE
                : percentageFee;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public BigDecimal getAmountOwed() {
        return amountOwed;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }
}