package com.banking_system.bank.exception;


public class AccountException extends BankingException {

    public enum Code {
        NOT_FOUND("ERR-ACC-001", "Account not found"),
        CLOSED("ERR-ACC-002", "Account is closed"),
        FROZEN("ERR-ACC-003", "Account is frozen"),
        CANNOT_FREEZE_CLOSED("ERR-ACC-004", "A closed account cannot be frozen"),
        CANNOT_UNFREEZE_CLOSED("ERR-ACC-005", "A closed account cannot be unfrozen"),
        NON_ZERO_BALANCE("ERR-ACC-006", "Account must have a zero balance before closing"),
        OUTSTANDING_DEBT("ERR-ACC-007", "Outstanding balance must be settled before closing"),
        BELOW_OPENING_MINIMUM("ERR-ACC-008", "Opening deposit must be at least the minimum balance"),
        ALREADY_CLOSED("ERR-ACC-009", "Account is already closed");

        private final String code;
        private final String message;

        Code(String code, String message) {
            this.code = code;
            this.message = message;
        }
    }

    private final Code code;

    public AccountException(Code code) {
        super(code.code, code.message);
        this.code = code;
    }

    public Code getCode() {
        return code;
    }
}
