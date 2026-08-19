package com.banking_system.bank.fee;

import com.banking_system.bank.account.Account;
import com.banking_system.bank.domain.AccountNumber;
import com.banking_system.bank.domain.Money;
import com.banking_system.bank.service.AccountService;

import java.math.BigDecimal;

public class FeeCalculator {

    private final AccountService accountService;

    public FeeCalculator(
            AccountService accountService
    ) {
        this.accountService = accountService;
    }

    public BigDecimal calculateFee(
            AccountNumber accountNumber
    ) {

        Money.requireNonNull(accountNumber);

        Account account =
                accountService.getAccount(accountNumber);

        return Money.round(
                account.monthlyFee()
        );
    }
}