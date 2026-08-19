package com.banking_system.bank.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class Transaction {

    private final TransactionType type;
    private final BigDecimal amount;
    private final LocalDateTime timestamp;
    private final AccountNumber sourceAccount;
    private final AccountNumber destinationAccount;
    private final TransactionStatus status;

    public Transaction(
            TransactionType type,
            BigDecimal amount,
            LocalDateTime timestamp,
            AccountNumber sourceAccount,
            AccountNumber destinationAccount,
            TransactionStatus status
    ) {
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.status = status;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public AccountNumber getSourceAccount() {
        return sourceAccount;
    }

    public AccountNumber getDestinationAccount() {
        return destinationAccount;
    }

    public TransactionStatus getStatus() {
        return status;
    }
}