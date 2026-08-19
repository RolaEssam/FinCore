package com.banking_system.bank.repository;

import com.banking_system.bank.account.Account;
import com.banking_system.bank.domain.AccountNumber;

import java.util.List;
import java.util.Optional;

public interface AccountRepository {

    void saveAccount(Account account);

    Optional<Account> findByAccountNumber(
            AccountNumber accountNumber
    );

    List<Account> findAll();
}