package com.banking_system.bank.domain;


import java.util.Objects;
import java.util.UUID;

public record TransactionId(String value) {

    public TransactionId {
        Objects.requireNonNull(value, "TransactionId value must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("TransactionId value must not be blank");
        }
    }

    public static TransactionId generate() {
        return new TransactionId("TXN-" + UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value;
    }
}