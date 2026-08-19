package com.banking_system.bank.repository;

import com.banking_system.bank.account.Account;
import com.banking_system.bank.domain.AccountNumber;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAccountRepository
        implements AccountRepository {

    private final Map<AccountNumber, Account> accounts =
            new ConcurrentHashMap<>();

    @Override
    public void saveAccount(Account account) {

        if (account == null) {
            throw new IllegalArgumentException(
                    "Account must not be null"
            );
        }

        accounts.put(
                account.getAccountNumber(),
                account
        );
    }

    @Override
    public Optional<Account> findByAccountNumber(
            AccountNumber accountNumber
    ) {

        if (accountNumber == null) {
            throw new IllegalArgumentException(
                    "Account number must not be null"
            );
        }

        return Optional.ofNullable(
                accounts.get(accountNumber)
        );
    }

    @Override
    public List<Account> findAll() {

        return List.copyOf(
                accounts.values()
        );
    }
}