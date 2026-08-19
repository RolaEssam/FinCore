package com.banking_system.bank.exception;


public class CustomerException extends BankingException {

    public enum Code {
        NOT_FOUND("ERR-CUS-001", "Customer not found"),
        DUPLICATE_NATIONAL_ID("ERR-CUS-002", "A customer with this national ID already exists"),
        NAME_IMMUTABLE("ERR-CUS-003", "Name cannot be changed"),
        NATIONAL_ID_IMMUTABLE("ERR-CUS-004", "National ID cannot be changed");

        private final String code;
        private final String message;

        Code(String code, String message) {
            this.code = code;
            this.message = message;
        }
    }

    private final Code code;

    public CustomerException(Code code) {
        super(code.code, code.message);
        this.code = code;
    }

    public Code getCode() {
        return code;
    }
}
