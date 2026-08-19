package com.banking_system.bank.domain;


import com.banking_system.bank.exception.ValidationException;
import com.banking_system.bank.exception.ValidationException.Code;


public record Address(String street, String city, String governorate, String postalCode) {

    private static final int MAX_STREET_LENGTH = 200;
    private static final int MAX_CITY_LENGTH = 100;
    private static final int MAX_GOVERNORATE_LENGTH = 100;

    public Address {
        if (isBlank(street) || street.length() > MAX_STREET_LENGTH
                || isBlank(city) || city.length() > MAX_CITY_LENGTH
                || isBlank(governorate) || governorate.length() > MAX_GOVERNORATE_LENGTH) {
            throw new ValidationException(Code.ADDRESS_INCOMPLETE);
        }
        //.matches de bt-return true or false w el postal code lazem yb2a 5 numbers with no letters , \d means
        //one digit from 0 to 9
        if (postalCode != null && !postalCode.isBlank() && !postalCode.matches("\\d{5}")) {
            throw new ValidationException(Code.ADDRESS_INCOMPLETE);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}