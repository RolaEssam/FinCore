package com.banking_system.bank.payment;

import com.banking_system.bank.domain.AccountNumber;
import com.banking_system.bank.domain.TransactionStatus;

import java.math.BigDecimal;

public class MobileWalletPaymentProvider
        implements PaymentProvider {

    @Override
    public TransactionStatus processPayment(
            AccountNumber accountNumber,
            BigDecimal amount
    ) {

        return TransactionStatus.SUCCEEDED;
    }
}