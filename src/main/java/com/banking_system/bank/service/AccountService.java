package com.banking_system.bank.service;

import com.banking_system.bank.account.Account;
import com.banking_system.bank.account.CreditCardAccount;
import com.banking_system.bank.account.CurrentAccount;
import com.banking_system.bank.account.PremiumSavingsAccount;
import com.banking_system.bank.account.SavingsAccount;
import com.banking_system.bank.domain.AccountNumber;
import com.banking_system.bank.domain.Customer;
import com.banking_system.bank.domain.CustomerId;
import com.banking_system.bank.domain.Money;
import com.banking_system.bank.exception.AccountException;
import com.banking_system.bank.exception.CustomerException;
import com.banking_system.bank.repository.AccountRepository;
import com.banking_system.bank.repository.CustomerRepository;

import java.math.BigDecimal;

public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository
    ) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    public Account openCurrentAccount(
            CustomerId customerId,
            BigDecimal openingBalance,
            BigDecimal overdraftLimit
    ) {

        Customer customer = getCustomer(customerId);

        Account account = new CurrentAccount(
                customer,
                openingBalance,
                overdraftLimit
        );

        accountRepository.saveAccount(account);

        customer.linkAccount(
                account.getAccountNumber()
        );

        customerRepository.save(customer);

        return account;
    }

    public Account openSavingsAccount(
            CustomerId customerId,
            BigDecimal openingBalance,
            BigDecimal interestRate
    ) {

        Customer customer = getCustomer(customerId);

        Account account = new SavingsAccount(
                customer,
                openingBalance,
                interestRate
        );

        accountRepository.saveAccount(account);

        customer.linkAccount(
                account.getAccountNumber()
        );

        customerRepository.save(customer);

        return account;
    }

    public Account openPremiumSavingsAccount(
            CustomerId customerId,
            BigDecimal openingBalance,
            BigDecimal interestRate
    ) {

        Customer customer = getCustomer(customerId);

        Account account = new PremiumSavingsAccount(
                customer,
                openingBalance,
                interestRate
        );

        accountRepository.saveAccount(account);

        customer.linkAccount(
                account.getAccountNumber()
        );

        customerRepository.save(customer);

        return account;
    }

    public Account openCreditCardAccount(
            CustomerId customerId,
            BigDecimal creditLimit,
            BigDecimal interestRate
    ) {

        Customer customer = getCustomer(customerId);

        Account account = new CreditCardAccount(
                customer,
                creditLimit,
                interestRate
        );

        accountRepository.saveAccount(account);

        customer.linkAccount(
                account.getAccountNumber()
        );

        customerRepository.save(customer);

        return account;
    }

    public Account getAccount(
            AccountNumber accountNumber
    ) {

        Money.requireNonNull(accountNumber);

        return accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(
                        () -> new AccountException(
                                AccountException.Code.NOT_FOUND
                        )
                );
    }

    public void freezeAccount(
            AccountNumber accountNumber
    ) {

        Account account = getAccount(accountNumber);

        account.freeze();

        accountRepository.saveAccount(account);
    }

    public void unfreezeAccount(
            AccountNumber accountNumber
    ) {

        Account account = getAccount(accountNumber);

        account.unfreeze();

        accountRepository.saveAccount(account);
    }

    public void closeAccount(
            AccountNumber accountNumber
    ) {

        Account account = getAccount(accountNumber);

        account.close();

        accountRepository.saveAccount(account);
    }

    public BigDecimal getBalance(
            AccountNumber accountNumber
    ) {

        return getAccount(accountNumber)
                .getBalance();
    }

    public BigDecimal getAvailableBalance(
            AccountNumber accountNumber
    ) {

        return getAccount(accountNumber)
                .availableBalance();
    }

    private Customer getCustomer(
            CustomerId customerId
    ) {

        Money.requireNonNull(customerId);

        return customerRepository
                .findById(customerId)
                .orElseThrow(
                        () -> new CustomerException(
                                CustomerException.Code.NOT_FOUND
                        )
                );
    }
    public void saveAccount(Account account) {
        Money.requireNonNull(account);

        accountRepository.saveAccount(account);
    }
}