package com.banking_system.bank.repository;

import com.banking_system.bank.domain.AccountNumber;
import com.banking_system.bank.domain.Transaction;

import java.util.List;

public interface TransactionRepository {

    void save(Transaction transaction);

    List<Transaction> findByAccount(
            AccountNumber accountNumber
    );
}