package com.banking_system.bank.exception;


public class ValidationException extends BankingException {

    public enum Code {
        NULL_ARGUMENT("ERR-VAL-001", "Required value is missing"),
        BLANK_FIELD("ERR-VAL-002", "Field must not be blank"),
        AMOUNT_NULL("ERR-VAL-003", "Amount is required"),
        AMOUNT_NOT_POSITIVE("ERR-VAL-004", "Amount must be greater than zero"),
        AMOUNT_BELOW_MINIMUM("ERR-VAL-005", "Amount is below the minimum of 0.01 EGP"),
        AMOUNT_ABOVE_MAXIMUM("ERR-VAL-006", "Amount exceeds the maximum of 500,000.00 EGP"),
        AMOUNT_TOO_MANY_DECIMALS("ERR-VAL-007", "Amount must have at most 2 decimal places"),
        NATIONAL_ID_WRONG_LENGTH("ERR-VAL-008", "National ID must be exactly 14 digits"),
        NATIONAL_ID_NOT_DIGITS("ERR-VAL-009", "National ID must contain digits only"),
        MOBILE_WRONG_LENGTH("ERR-VAL-010", "Mobile number must be exactly 11 digits"),
        MOBILE_WRONG_PREFIX("ERR-VAL-011", "Mobile number must start with 01"),
        NAME_WRONG_LENGTH("ERR-VAL-012", "Name must be between 3 and 100 characters"),
        NAME_INVALID_CHARACTERS("ERR-VAL-013", "Name must contain letters and spaces only"),
        ADDRESS_INCOMPLETE("ERR-VAL-014", "Street, city and governorate are required"),
        INTEREST_RATE_OUT_OF_RANGE("ERR-VAL-015", "Rate must be between 0 and 100"),
        LIMIT_NEGATIVE("ERR-VAL-016", "Limit must not be negative");

        private final String code;
        private final String message;

        Code(String code, String message) {
            this.code = code;
            this.message = message;
        }
    }

    private final Code code;

    public ValidationException(Code code) {
        super(code.code, code.message);
        this.code = code;
    }

    public Code getCode() {
        return code;
    }
}