package com.banking_system.bank.exception;


public class NotificationException extends BankingException {

    public enum Code {
        DELIVERY_FAILED("ERR-NOT-001", "Notification delivery failed");

        private final String code;
        private final String message;

        Code(String code, String message) {
            this.code = code;
            this.message = message;
        }
    }

    private final Code code;

    public NotificationException(Code code, Throwable cause) {
        super(code.code, code.message);
        if (cause != null) { //The original exception/error that caused this new exception.
            initCause(cause);
        }
        this.code = code;
    }

    public NotificationException(Code code) {
        this(code, null);
    }

    public Code getCode() {
        return code;
    }
}