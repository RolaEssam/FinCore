package com.banking_system.bank;

import com.banking_system.bank.account.Account;
import com.banking_system.bank.account.SavingsAccount;
import com.banking_system.bank.domain.AccountNumber;
import com.banking_system.bank.domain.AccountStatus;
import com.banking_system.bank.domain.Address;
import com.banking_system.bank.domain.Customer;
import com.banking_system.bank.domain.Transaction;
import com.banking_system.bank.domain.TransactionStatus;
import com.banking_system.bank.domain.TransactionType;
import com.banking_system.bank.exception.AccountException;
import com.banking_system.bank.exception.TransactionException;
import com.banking_system.bank.notification.EmailNotificationSender;
import com.banking_system.bank.notification.NotificationSender;
import com.banking_system.bank.notification.SmsNotificationSender;
import com.banking_system.bank.payment.BankTransferPaymentProvider;
import com.banking_system.bank.payment.CardNetworkPaymentProvider;
import com.banking_system.bank.payment.MobileWalletPaymentProvider;
import com.banking_system.bank.payment.PaymentProvider;
import com.banking_system.bank.repository.AccountRepository;
import com.banking_system.bank.repository.CustomerRepository;
import com.banking_system.bank.repository.InMemoryAccountRepository;
import com.banking_system.bank.repository.InMemoryCustomerRepository;
import com.banking_system.bank.repository.InMemoryTransactionRepository;
import com.banking_system.bank.repository.TransactionRepository;
import com.banking_system.bank.service.AccountService;
import com.banking_system.bank.fee.FeeCalculator;
import com.banking_system.bank.service.TransactionService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BankingSystemTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println();
        System.out.println("========================================");
        System.out.println("       BANKING SYSTEM TESTING");
        System.out.println("========================================");

        testAccountOperations();

        testAccountLifecycle();

        testAccountService();

        testTransactionService();

        testTransactionRepository();

        testFeeCalculator();

        testPaymentProviders();

        testNotifications();

        printTestSummary();
    }

    // =====================================================
    // ACCOUNT OPERATIONS
    // =====================================================

    private static void testAccountOperations() {

        System.out.println();
        System.out.println("--- ACCOUNT OPERATIONS ---");

        Customer customer = createCustomer();

        Account account =
                new SavingsAccount(
                        customer,
                        new BigDecimal("1000"),
                        new BigDecimal("0.05")
                );

        // Deposit
        account.deposit(
                new BigDecimal("500")
        );

        assertEquals(
                new BigDecimal("1500.00"),
                account.getBalance(),
                "Deposit"
        );

        // Withdrawal
        account.withdraw(
                new BigDecimal("300")
        );

        assertEquals(
                new BigDecimal("700.00"),
                account.availableBalance(),
                "Available balance"
        );

        assertEquals(
                new BigDecimal("1200.00"),
                account.getBalance(),
                "Withdrawal"
        );

        // Insufficient balance
        assertThrows(
                TransactionException.class,
                () -> account.withdraw(
                        new BigDecimal("2000")
                ),
                "Reject insufficient withdrawal"
        );
    }

    //===============================================================
    //TEST INTEREST
    //===============================================================

    private static void testSavingsInterest() {

        System.out.println();
        System.out.println("--- SAVINGS INTEREST ---");

        Customer customer = createCustomer();

        SavingsAccount account =
                new SavingsAccount(
                        customer,
                        new BigDecimal("1000"),
                        new BigDecimal("12.00")
                );

        BigDecimal interest =
                account.monthlyInterest();

        assertEquals(
                new BigDecimal("10.00"),
                interest,
                "Calculate monthly interest"
        );

        account.applyInterest();

        assertEquals(
                new BigDecimal("1010.00"),
                account.getBalance(),
                "Apply monthly interest"
        );
    }







    // =====================================================
    // ACCOUNT LIFECYCLE
    // =====================================================

    private static void testAccountLifecycle() {

        System.out.println();
        System.out.println("--- ACCOUNT LIFECYCLE ---");

        Customer customer = createCustomer();

        Account account =
                new SavingsAccount(
                        customer,
                        new BigDecimal("1000"),
                        new BigDecimal("5.00")
                );

        // ---------------------------------------------
        // Initially ACTIVE
        // ---------------------------------------------

        assertEquals(
                AccountStatus.ACTIVE,
                account.getStatus(),
                "Account initially active"
        );

        // ---------------------------------------------
        // Freeze
        // ---------------------------------------------

        account.freeze();

        assertEquals(
                AccountStatus.FROZEN,
                account.getStatus(),
                "Freeze account"
        );

        // ---------------------------------------------
        // Unfreeze
        // ---------------------------------------------

        account.unfreeze();

        assertEquals(
                AccountStatus.ACTIVE,
                account.getStatus(),
                "Unfreeze account"
        );

        // ---------------------------------------------
        // Closing non-zero account should fail
        // ---------------------------------------------

        assertThrows(
                AccountException.class,
                account::close,
                "Reject closing non-zero account"
        );
    }
    // =====================================================
    // ACCOUNT SERVICE
    // =====================================================

    private static void testAccountService() {

        System.out.println();
        System.out.println("--- ACCOUNT SERVICE ---");

        CustomerRepository customerRepository =
                new InMemoryCustomerRepository();

        AccountRepository accountRepository =
                new InMemoryAccountRepository();

        AccountService accountService =
                new AccountService(
                        accountRepository,
                        customerRepository
                );

        Customer customer = createCustomer();

        customerRepository.save(customer);

        // ---------------------------------------------
        // Savings Account
        // ---------------------------------------------

        Account savings =
                accountService.openSavingsAccount(
                        customer.getCustomerId(),
                        new BigDecimal("1000"),
                        new BigDecimal("0.05")
                );

        assertEquals(
                new BigDecimal("1000.00"),
                savings.getBalance(),
                "Open savings account"
        );

        // ---------------------------------------------
        // Current Account
        // ---------------------------------------------

        Account current =
                accountService.openCurrentAccount(
                        customer.getCustomerId(),
                        new BigDecimal("2000"),
                        new BigDecimal("500")
                );

        assertEquals(
                new BigDecimal("2000.00"),
                current.getBalance(),
                "Open current account"
        );

        // ---------------------------------------------
        // Premium Savings Account
        // ---------------------------------------------

        Account premium =
                accountService.openPremiumSavingsAccount(
                        customer.getCustomerId(),
                        new BigDecimal("50000"),
                        new BigDecimal("12.00")
                );

        assertEquals(
                new BigDecimal("50000.00"),
                premium.getBalance(),
                "Open premium savings account"
        );

        // ---------------------------------------------
        // Credit Card Account
        // ---------------------------------------------

        Account creditCard =
                accountService.openCreditCardAccount(
                        customer.getCustomerId(),
                        new BigDecimal("10000"),
                        new BigDecimal("0.20")
                );

        assertEquals(
                new BigDecimal("0.00"),
                creditCard.getBalance(),
                "Open credit card account"
        );

        // ---------------------------------------------
        // Get account
        // ---------------------------------------------

        Account found =
                accountService.getAccount(
                        savings.getAccountNumber()
                );

        assertEquals(
                savings.getAccountNumber(),
                found.getAccountNumber(),
                "Find account"
        );
    }

    // =====================================================
    // TRANSACTION SERVICE
    // =====================================================

    private static void testTransactionService() {

        System.out.println();
        System.out.println("--- TRANSACTION SERVICE ---");

        CustomerRepository customerRepository =
                new InMemoryCustomerRepository();

        AccountRepository accountRepository =
                new InMemoryAccountRepository();

        TransactionRepository transactionRepository =
                new InMemoryTransactionRepository();

        AccountService accountService =
                new AccountService(
                        accountRepository,
                        customerRepository
                );

        TransactionService transactionService =
                new TransactionService(
                        accountService,
                        transactionRepository
                );

        // ---------------------------------------------
        // Create customers
        // ---------------------------------------------

        Customer sourceCustomer =
                createCustomer();

        Customer destinationCustomer =
                createSecondCustomer();

        customerRepository.save(sourceCustomer);
        customerRepository.save(destinationCustomer);

        // ---------------------------------------------
        // Create accounts
        // ---------------------------------------------

        Account source =
                accountService.openSavingsAccount(
                        sourceCustomer.getCustomerId(),
                        new BigDecimal("1000"),
                        new BigDecimal("0.05")
                );

        Account destination =
                accountService.openSavingsAccount(
                        destinationCustomer.getCustomerId(),
                        new BigDecimal("500"),
                        new BigDecimal("0.05")
                );

        // ---------------------------------------------
        // Transfer
        // ---------------------------------------------

        Transaction transaction =
                transactionService.transfer(
                        source.getAccountNumber(),
                        destination.getAccountNumber(),
                        new BigDecimal("300")
                );

        // Source balance
        assertEquals(
                new BigDecimal("700.00"),
                source.getBalance(),
                "Source balance after transfer"
        );

        // Destination balance
        assertEquals(
                new BigDecimal("800.00"),
                destination.getBalance(),
                "Destination balance after transfer"
        );

        // Transaction type
        assertEquals(
                TransactionType.TRANSFER,
                transaction.getType(),
                "Transaction type"
        );

        // Transaction status
        assertEquals(
                TransactionStatus.SUCCEEDED,
                transaction.getStatus(),
                "Transaction status"
        );

        // ---------------------------------------------
        // Same account transfer
        // ---------------------------------------------

        assertThrows(
                TransactionException.class,
                () -> transactionService.transfer(
                        source.getAccountNumber(),
                        source.getAccountNumber(),
                        new BigDecimal("100")
                ),
                "Reject same-account transfer"
        );
    }

    // =====================================================
    // TRANSACTION REPOSITORY
    // =====================================================

    private static void testTransactionRepository() {

        System.out.println();
        System.out.println("--- TRANSACTION REPOSITORY ---");

        TransactionRepository repository =
                new InMemoryTransactionRepository();

        Customer customer1 =
                createCustomer();

        Customer customer2 =
                createSecondCustomer();

        Account account1 =
                new SavingsAccount(
                        customer1,
                        new BigDecimal("1000"),
                        new BigDecimal("0.05")
                );

        Account account2 =
                new SavingsAccount(
                        customer2,
                        new BigDecimal("1000"),
                        new BigDecimal("0.05")
                );

        Transaction transaction =
                new Transaction(
                        TransactionType.TRANSFER,
                        new BigDecimal("200"),
                        LocalDateTime.now(),
                        account1.getAccountNumber(),
                        account2.getAccountNumber(),
                        TransactionStatus.SUCCEEDED
                );

        repository.save(transaction);

        int transactionCount =
                repository.findByAccount(
                        account1.getAccountNumber()
                ).size();

        assertEquals(
                1,
                transactionCount,
                "Find transaction by account"
        );
    }

    // =====================================================
    // FEE CALCULATOR
    // =====================================================

    private static void testFeeCalculator() {

        System.out.println();
        System.out.println("--- FEE CALCULATOR ---");

        CustomerRepository customerRepository =
                new InMemoryCustomerRepository();

        AccountRepository accountRepository =
                new InMemoryAccountRepository();

        AccountService accountService =
                new AccountService(
                        accountRepository,
                        customerRepository
                );

        Customer customer =
                createCustomer();

        customerRepository.save(customer);

        Account account =
                accountService.openSavingsAccount(
                        customer.getCustomerId(),
                        new BigDecimal("1000"),
                        new BigDecimal("0.05")
                );

        FeeCalculator feeCalculator =
                new FeeCalculator(accountService);

        BigDecimal calculatedFee =
                feeCalculator.calculateFee(
                        account.getAccountNumber()
                );

        assertEquals(
                account.monthlyFee(),
                calculatedFee,
                "Calculate account fee"
        );
    }

    // =====================================================
    // PAYMENT PROVIDERS
    // =====================================================

    private static void testPaymentProviders() {

        System.out.println();
        System.out.println("--- PAYMENT PROVIDERS ---");

        Customer customer =
                createCustomer();

        Account account =
                new SavingsAccount(
                        customer,
                        new BigDecimal("1000"),
                        new BigDecimal("0.05")
                );

        BigDecimal amount =
                new BigDecimal("100");

        // ---------------------------------------------
        // Bank Transfer
        // ---------------------------------------------

        PaymentProvider bankTransfer =
                new BankTransferPaymentProvider();

        assertEquals(
                TransactionStatus.SUCCEEDED,
                bankTransfer.processPayment(
                        account.getAccountNumber(),
                        amount
                ),
                "Bank transfer payment"
        );

        // ---------------------------------------------
        // Card Network
        // ---------------------------------------------

        PaymentProvider card =
                new CardNetworkPaymentProvider();

        assertEquals(
                TransactionStatus.SUCCEEDED,
                card.processPayment(
                        account.getAccountNumber(),
                        amount
                ),
                "Card network payment"
        );

        // ---------------------------------------------
        // Mobile Wallet
        // ---------------------------------------------

        PaymentProvider wallet =
                new MobileWalletPaymentProvider();

        assertEquals(
                TransactionStatus.SUCCEEDED,
                wallet.processPayment(
                        account.getAccountNumber(),
                        amount
                ),
                "Mobile wallet payment"
        );
    }

    // =====================================================
    // NOTIFICATION TESTS
    // =====================================================

    private static void testNotifications() {

        System.out.println();
        System.out.println("--- NOTIFICATIONS ---");

        // ---------------------------------------------
        // Email
        // ---------------------------------------------

        NotificationSender emailSender =
                new EmailNotificationSender();

        emailSender.send(
                "test@example.com",
                "Your transfer was successful."
        );

        pass("Email notification");

        // ---------------------------------------------
        // SMS
        // ---------------------------------------------

        NotificationSender smsSender =
                new SmsNotificationSender();

        smsSender.send(
                "01012345678",
                "Your transfer was successful."
        );

        pass("SMS notification");
    }

    // =====================================================
    // CREATE TEST CUSTOMER
    // =====================================================

    private static Customer createCustomer() {

        Address address =
                new Address(
                        "15 Main Street",
                        "Cairo",
                        "Cairo",
                        "11511"
                );

        return Customer.register(
                "Rola Essam",
                "12345678901234",
                "01012345678",
                address
        );
    }

    // =====================================================
    // CREATE SECOND TEST CUSTOMER
    // =====================================================

    private static Customer createSecondCustomer() {

        Address address =
                new Address(
                        "20 Nile Street",
                        "Giza",
                        "Giza",
                        "12511"
                );

        return Customer.register(
                "Sara Ahmed",
                "23456789012345",
                "01112345678",
                address
        );
    }

    // =====================================================
    // ASSERT EQUALS
    // =====================================================

    private static void assertEquals(
            Object expected,
            Object actual,
            String testName
    ) {

        if (expected == null
                ? actual == null
                : expected.equals(actual)) {

            pass(testName);

        } else {

            failed++;

            System.out.println(
                    "[FAIL] " + testName
            );

            System.out.println(
                    "       Expected: " + expected
            );

            System.out.println(
                    "       Actual:   " + actual
            );
        }
    }

    // =====================================================
    // ASSERT THROWS
    // =====================================================

    private static void assertThrows(
            Class<? extends Exception> expectedException,
            Runnable action,
            String testName
    ) {

        try {

            action.run();

            failed++;

            System.out.println(
                    "[FAIL] " + testName
            );

            System.out.println(
                    "       Expected exception: "
                            + expectedException.getSimpleName()
            );

        } catch (Exception exception) {

            if (expectedException.isInstance(exception)) {

                pass(testName);

            } else {

                failed++;

                System.out.println(
                        "[FAIL] " + testName
                );

                System.out.println(
                        "       Expected: "
                                + expectedException.getSimpleName()
                );

                System.out.println(
                        "       Actual: "
                                + exception.getClass()
                                .getSimpleName()
                );
            }
        }
    }

    // =====================================================
    // PASS
    // =====================================================

    private static void pass(String testName) {

        passed++;

        System.out.println(
                "[PASS] " + testName
        );
    }

    // =====================================================
    // SUMMARY
    // =====================================================

    private static void printTestSummary() {

        System.out.println();
        System.out.println(
                "========================================"
        );

        System.out.println(
                "             TEST SUMMARY"
        );

        System.out.println(
                "========================================"
        );

        System.out.println(
                "Passed : " + passed
        );

        System.out.println(
                "Failed : " + failed
        );

        System.out.println(
                "Total  : " + (passed + failed)
        );

        System.out.println(
                "========================================"
        );

        if (failed == 0) {

            System.out.println(
                    "       ALL TESTS PASSED"
            );

        } else {

            System.out.println(
                    "       SOME TESTS FAILED"
            );
        }

        System.out.println(
                "========================================"
        );
    }
}