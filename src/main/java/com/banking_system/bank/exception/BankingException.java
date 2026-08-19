package com.banking_system.bank.exception;


public abstract class BankingException extends RuntimeException {

    private final String errorCode;

    protected BankingException(String errorCode, String message) {
        super(message); //get this message
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}