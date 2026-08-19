package com.banking_system.bank.exception;


public class PaymentException extends BankingException {

    public enum Code {
        DECLINED("ERR-PAY-001", "Payment was declined by the provider"),
        TIMEOUT("ERR-PAY-002", "Payment provider did not respond"),
        PROVIDER_ERROR("ERR-PAY-003", "Payment provider error"),
        PROVIDER_UNAVAILABLE("ERR-PAY-004", "Payment provider is unavailable");

        private final String code;
        private final String message;

        Code(String code, String message) {
            this.code = code;
            this.message = message;
        }
    }

    private final Code code;

    public PaymentException(Code code) {
        super(code.code, code.message);
        this.code = code;
    }

    public PaymentException(Code code, Throwable cause) {
        super(code.code, code.message);
        initCause(cause);
        this.code = code;
    }

    public Code getCode() {
        return code;
    }
}