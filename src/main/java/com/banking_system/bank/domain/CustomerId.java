package com.banking_system.bank.domain;

import java.util.Objects;
import java.util.UUID;


public record CustomerId(String value) {

    public CustomerId {
        Objects.requireNonNull(value, "CustomerId value must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("CustomerId value must not be blank");
        }
    }

    public static CustomerId generate() {
        return new CustomerId("CUST-" + UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value;
    }
}