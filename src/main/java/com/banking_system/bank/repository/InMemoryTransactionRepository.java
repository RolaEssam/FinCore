package com.banking_system.bank.repository;

import com.banking_system.bank.domain.AccountNumber;
import com.banking_system.bank.domain.Transaction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InMemoryTransactionRepository
        implements TransactionRepository {

    private final List<Transaction> transactions =
            new ArrayList<>();

    @Override
    public void save(Transaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException(
                    "Transaction must not be null"
            );
        }

        transactions.add(transaction);
    }

    @Override
    public List<Transaction> findByAccount(
            AccountNumber accountNumber
    ) {

        if (accountNumber == null) {
            throw new IllegalArgumentException(
                    "Account number must not be null"
            );
        }

        return transactions.stream()
                .filter(transaction ->
                        accountNumber.equals(
                                transaction.getSourceAccount()
                        )
                                ||
                                accountNumber.equals(
                                        transaction.getDestinationAccount()
                                )
                )
                .sorted(
                        Comparator.comparing(
                                Transaction::getTimestamp
                        ).reversed()
                )
                .toList();
    }
}