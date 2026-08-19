package com.banking_system.bank.account;

import com.banking_system.bank.domain.Customer;
import com.banking_system.bank.domain.Money;
import com.banking_system.bank.exception.AccountException;
import com.banking_system.bank.exception.TransactionException;
import com.banking_system.bank.exception.ValidationException;

import java.math.BigDecimal;
import java.time.YearMonth;

public final class PremiumSavingsAccount
        extends SavingsAccount {

    public static final BigDecimal MINIMUM_BALANCE =
            new BigDecimal("50000.00");

    public static final BigDecimal DEFAULT_INTEREST_RATE =
            new BigDecimal("12.00");

    public static final BigDecimal EXTRA_WITHDRAWAL_FEE =
            new BigDecimal("100.00");

    private static final int FREE_WITHDRAWALS_PER_MONTH = 3;

    private YearMonth withdrawalMonth;

    private int withdrawalsThisMonth;

    public PremiumSavingsAccount(
            Customer owner,
            BigDecimal openingBalance,
            BigDecimal interestRate
    ) {

        super(
                owner,
                validateOpeningBalance(openingBalance),
                MINIMUM_BALANCE,
                interestRate
        );

        this.withdrawalMonth = YearMonth.now();
        this.withdrawalsThisMonth = 0;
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
                MINIMUM_BALANCE
        ) < 0) {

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

    @Override
    public void withdraw(BigDecimal amount) {

        validateOutflowState();

        BigDecimal value =
                Money.validateTransactionAmount(amount);

        resetMonthlyCounterIfNeeded();

        BigDecimal fee;

        if (withdrawalsThisMonth
                < FREE_WITHDRAWALS_PER_MONTH) {

            fee = Money.ZERO;

        } else {

            fee = EXTRA_WITHDRAWAL_FEE;
        }

        BigDecimal total =
                Money.round(value.add(fee));

        BigDecimal resultingBalance =
                getBalance().subtract(total);

        if (resultingBalance.compareTo(
                MINIMUM_BALANCE
        ) < 0) {

            throw new TransactionException(
                    TransactionException.Code.BELOW_MINIMUM_BALANCE
            );
        }

        decreaseBalance(total);

        withdrawalsThisMonth++;
    }

    @Override
    public BigDecimal monthlyInterest() {

        BigDecimal monthlyRate =
                getInterestRate().divide(
                        new BigDecimal("1200"),
                        10,
                        Money.ROUNDING
                );

        return Money.round(
                getBalance().multiply(monthlyRate)
        );
    }

    public int getWithdrawalsThisMonth() {

        resetMonthlyCounterIfNeeded();

        return withdrawalsThisMonth;
    }

    private void resetMonthlyCounterIfNeeded() {

        YearMonth currentMonth =
                YearMonth.now();

        if (!currentMonth.equals(withdrawalMonth)) {

            withdrawalMonth = currentMonth;
            withdrawalsThisMonth = 0;
        }
    }
}