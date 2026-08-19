package com.banking_system.bank.service;

import com.banking_system.bank.account.Account;
import com.banking_system.bank.domain.*;
import com.banking_system.bank.exception.TransactionException;
import com.banking_system.bank.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionService {

    private final AccountService accountService;
    private final TransactionRepository transactionRepository;

    public TransactionService(
            AccountService accountService,
            TransactionRepository transactionRepository
    ) {
        this.accountService = accountService;
        this.transactionRepository = transactionRepository;
    }

    public Transaction transfer(
            AccountNumber sourceAccountNumber,
            AccountNumber destinationAccountNumber,
            BigDecimal amount
    ) {

        Money.requireNonNull(sourceAccountNumber);
        Money.requireNonNull(destinationAccountNumber);
        Money.requireNonNull(amount);

        validateDifferentAccounts(
                sourceAccountNumber,
                destinationAccountNumber
        );

        Money.validateTransactionAmount(amount);

        Account sourceAccount =
                accountService.getAccount(sourceAccountNumber);

        Account destinationAccount =
                accountService.getAccount(destinationAccountNumber);

        sourceAccount.withdraw(amount);
        destinationAccount.deposit(amount);


        accountService.saveAccount(sourceAccount);
        accountService.saveAccount(destinationAccount);

        Transaction transaction = new Transaction(
                TransactionType.TRANSFER,
                amount,
                LocalDateTime.now(),
                sourceAccountNumber,
                destinationAccountNumber,
                TransactionStatus.SUCCEEDED
        );
        transactionRepository.save(transaction);

        return transaction;
    }

    private void validateDifferentAccounts(
            AccountNumber sourceAccountNumber,
            AccountNumber destinationAccountNumber
    ) {

        if (sourceAccountNumber.equals(destinationAccountNumber)) {
            throw new TransactionException(
                    TransactionException.Code.SAME_ACCOUNT
            );
        }
    }
}