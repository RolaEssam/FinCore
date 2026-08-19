package com.banking_system.bank.domain;

import com.banking_system.bank.exception.CustomerException;
import com.banking_system.bank.exception.ValidationException;
import com.banking_system.bank.exception.ValidationException.Code;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;


public final class Customer {

    private static final Pattern NAME_CHARACTERS = Pattern.compile("^[\\p{L} ]+$"); //only letters and spaces
    private static final Pattern NATIONAL_ID_DIGITS = Pattern.compile("^\\d+$"); //only digits
    private static final Pattern MOBILE_FORMAT = Pattern.compile("^\\d{11}$");

    private final CustomerId customerId;
    private final String fullName;
    private final String nationalId;
    private String mobileNumber;
    private Address address;
    private final List<AccountNumber> accountNumbers = new ArrayList<>();

    private Customer(CustomerId customerId, String fullName, String nationalId,
                     String mobileNumber, Address address) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.nationalId = nationalId;
        this.mobileNumber = mobileNumber;
        this.address = address;
    }


    public static Customer register(String fullName, String nationalId,
                                    String mobileNumber, Address address) {
        validateFullName(fullName);
        validateNationalId(nationalId);
        validateMobileNumber(mobileNumber);
        Money.requireNonNull(address);
        return new Customer(CustomerId.generate(), fullName, nationalId, mobileNumber, address);
    }

    private static void validateFullName(String fullName) {
        Money.requireNonBlank(fullName);
        if (fullName.length() < 3 || fullName.length() > 100) {
            throw new ValidationException(Code.NAME_WRONG_LENGTH);
        }
        if (!NAME_CHARACTERS.matcher(fullName).matches()) {
            throw new ValidationException(Code.NAME_INVALID_CHARACTERS);
        }
    }

    private static void validateNationalId(String nationalId) {
        Money.requireNonBlank(nationalId);
        if (nationalId.length() != 14) {
            throw new ValidationException(Code.NATIONAL_ID_WRONG_LENGTH);
        }
        if (!NATIONAL_ID_DIGITS.matcher(nationalId).matches()) {
            throw new ValidationException(Code.NATIONAL_ID_NOT_DIGITS);
        }
    }

    private static void validateMobileNumber(String mobileNumber) {
        Money.requireNonBlank(mobileNumber);
        if (!MOBILE_FORMAT.matcher(mobileNumber).matches()) {
            throw new ValidationException(Code.MOBILE_WRONG_LENGTH);
        }
        if (!mobileNumber.startsWith("01")) {
            throw new ValidationException(Code.MOBILE_WRONG_PREFIX);
        }
    }

    public void changeMobileNumber(String newMobileNumber) {
        validateMobileNumber(newMobileNumber);
        this.mobileNumber = newMobileNumber;
    }

    public void changeAddress(Address newAddress) {
        Money.requireNonNull(newAddress);
        this.address = newAddress;
    }


    public void linkAccount(AccountNumber accountNumber) {
        Money.requireNonNull(accountNumber);
        accountNumbers.add(accountNumber);
    }

    public CustomerId getCustomerId() {
        return customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public Address getAddress() {
        return address;
    }

    public List<AccountNumber> getAccountNumbers() {
        return List.copyOf(accountNumbers);
    }
}