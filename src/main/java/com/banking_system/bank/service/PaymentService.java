package com.banking_system.bank.service;

import com.banking_system.bank.account.Account;
import com.banking_system.bank.domain.AccountNumber;
import com.banking_system.bank.domain.Money;
import com.banking_system.bank.domain.Transaction;
import com.banking_system.bank.domain.TransactionStatus;
import com.banking_system.bank.domain.TransactionType;
import com.banking_system.bank.payment.PaymentProvider;
import com.banking_system.bank.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentService {

    private final AccountService accountService;
    private final TransactionRepository transactionRepository;
    private final PaymentProvider paymentProvider;

    public PaymentService(
            AccountService accountService,
            TransactionRepository transactionRepository,
            PaymentProvider paymentProvider
    ) {
        this.accountService = accountService;
        this.transactionRepository = transactionRepository;
        this.paymentProvider = paymentProvider;
    }

    public Transaction pay(
            AccountNumber sourceAccountNumber,
            BigDecimal amount
    ) {

        Money.requireNonNull(sourceAccountNumber);
        Money.requireNonNull(amount);

        Money.validateTransactionAmount(amount);

        Account account =
                accountService.getAccount(sourceAccountNumber);

        TransactionStatus status =
                paymentProvider.processPayment(
                        sourceAccountNumber,
                        amount
                );

        if (status == TransactionStatus.SUCCEEDED) {
            account.withdraw(amount);

            accountService.saveAccount(account);
        }

        Transaction transaction = new Transaction(
                TransactionType.PAYMENT,
                amount,
                LocalDateTime.now(),
                sourceAccountNumber,
                null,
                status
        );

        transactionRepository.save(transaction);

        return transaction;
    }
}