package com.banking_system.bank.account;

import com.banking_system.bank.domain.AccountNumber;
import com.banking_system.bank.domain.AccountStatus;
import com.banking_system.bank.domain.Customer;
import com.banking_system.bank.domain.Money;
import com.banking_system.bank.exception.AccountException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public abstract class Account {

    private final AccountNumber accountNumber;
    private final Customer owner;
    private final LocalDateTime createdAt;

    private BigDecimal balance;
    private AccountStatus status;

    protected Account(Customer owner, BigDecimal openingBalance) {
        Money.requireNonNull(owner);
        Money.requireNonNull(openingBalance);

        this.accountNumber = AccountNumber.generate();
        this.owner = owner;
        this.createdAt = LocalDateTime.now();

        this.balance = Money.round(openingBalance);
        this.status = AccountStatus.ACTIVE;
    }

    public final AccountNumber getAccountNumber() {
        return accountNumber;
    }

    public final Customer getOwner() {
        return owner;
    }

    public final LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public final AccountStatus getStatus() {
        return status;
    }

    public final BigDecimal getBalance() {
        return balance;
    }

    // --------------------------------------------------
    // Money operations
    // --------------------------------------------------

    public void deposit(BigDecimal amount) {
        validateMoneyOperationState(true);

        BigDecimal value = Money.validateTransactionAmount(amount);

        balance = Money.round(balance.add(value));
    }

    public abstract void withdraw(BigDecimal amount);

    public abstract BigDecimal availableBalance();

    // --------------------------------------------------
    // Fees & Interest
    // --------------------------------------------------

    public abstract BigDecimal monthlyFee();

    public abstract BigDecimal monthlyInterest();

    public abstract void applyInterest();

    // --------------------------------------------------
    // Account lifecycle
    // --------------------------------------------------

    public final void freeze() {

        if (status == AccountStatus.CLOSED) {
            throw new AccountException(
                    AccountException.Code.CANNOT_FREEZE_CLOSED
            );
        }

        // ACTIVE -> FROZEN
        // FROZEN -> FROZEN
        status = AccountStatus.FROZEN;
    }

    public final void unfreeze() {

        if (status == AccountStatus.CLOSED) {
            throw new AccountException(
                    AccountException.Code.CANNOT_UNFREEZE_CLOSED
            );
        }

        // FROZEN -> ACTIVE
        // ACTIVE -> ACTIVE
        status = AccountStatus.ACTIVE;
    }

    public final void close() {

        if (status == AccountStatus.CLOSED) {
            throw new AccountException(
                    AccountException.Code.ALREADY_CLOSED
            );
        }

        if (status == AccountStatus.FROZEN) {
            throw new AccountException(
                    AccountException.Code.CANNOT_FREEZE_CLOSED
            );
        }

        validateCloseState();

        status = AccountStatus.CLOSED;
    }

    protected void validateCloseState() {

        if (balance.signum() < 0) {
            throw new AccountException(
                    AccountException.Code.OUTSTANDING_DEBT
            );
        }

        if (!Money.equalValue(balance, Money.ZERO)) {
            throw new AccountException(
                    AccountException.Code.NON_ZERO_BALANCE
            );
        }
    }

    // --------------------------------------------------
    // Validation helpers
    // --------------------------------------------------

    protected final void validateMoneyOperationState(boolean allowFrozen) {

        if (status == AccountStatus.CLOSED) {
            throw new AccountException(
                    AccountException.Code.CLOSED
            );
        }

        if (!allowFrozen && status == AccountStatus.FROZEN) {
            throw new AccountException(
                    AccountException.Code.FROZEN
            );
        }
    }

    protected final void validateOutflowState() {
        validateMoneyOperationState(false);
    }

    // --------------------------------------------------
    // Balance helpers
    // --------------------------------------------------

    protected final void increaseBalance(BigDecimal amount) {
        balance = Money.round(balance.add(amount));
    }

    protected final void decreaseBalance(BigDecimal amount) {
        balance = Money.round(balance.subtract(amount));
    }

    protected final void setBalance(BigDecimal balance) {
        this.balance = Money.round(
                Objects.requireNonNull(balance)
        );
    }
}