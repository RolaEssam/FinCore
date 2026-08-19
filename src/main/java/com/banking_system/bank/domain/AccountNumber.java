package com.banking_system.bank.domain;


import java.util.Objects;
import java.util.UUID;

public record AccountNumber(String value) {

    public AccountNumber {
        Objects.requireNonNull(value, "AccountNumber value must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("AccountNumber value must not be blank");
        }
    }

    public static AccountNumber generate() {
        return new AccountNumber("ACC-" + UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value;
    }
}