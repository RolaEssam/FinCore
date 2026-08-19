package com.banking_system.bank.service;

import com.banking_system.bank.domain.AccountNumber;
import com.banking_system.bank.domain.Transaction;

import java.math.BigDecimal;

public class TransferService {

    private final TransactionService transactionService;

    public TransferService(
            TransactionService transactionService
    ) {
        this.transactionService = transactionService;
    }

    public Transaction transfer(
            AccountNumber sourceAccount,
            AccountNumber destinationAccount,
            BigDecimal amount
    ) {

        return transactionService.transfer(
                sourceAccount,
                destinationAccount,
                amount
        );
    }
}