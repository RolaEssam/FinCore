package com.banking_system.bank.exception;


public class TransactionException extends BankingException {

    public enum Code {
        INSUFFICIENT_FUNDS("ERR-TXN-001", "Insufficient funds"),
        BELOW_MINIMUM_BALANCE("ERR-TXN-002", "Withdrawal would breach the minimum balance"),
        OVERDRAFT_EXCEEDED("ERR-TXN-003", "Withdrawal exceeds the overdraft limit"),
        CREDIT_EXCEEDED("ERR-TXN-004", "Amount exceeds available credit"),
        SAME_ACCOUNT("ERR-TXN-005", "Source and destination must differ"),
        REPAYMENT_EXCEEDS_OWED("ERR-TXN-006", "Repayment exceeds the outstanding balance"),
        NOT_FOUND("ERR-TXN-007", "Transaction not found");

        private final String code;
        private final String message;

        Code(String code, String message) {
            this.code = code;
            this.message = message;
        }
    }

    private final Code code;

    public TransactionException(Code code) {
        super(code.code, code.message);
        this.code = code;
    }

    public Code getCode() {
        return code;
    }
}