package com.banking_system.bank.payment;

import com.banking_system.bank.domain.AccountNumber;
import com.banking_system.bank.domain.TransactionStatus;

import java.math.BigDecimal;

public interface PaymentProvider {

    TransactionStatus processPayment(
            AccountNumber accountNumber,
            BigDecimal amount
    );
}