package com.banking_system.bank.service;


import com.banking_system.bank.domain.Address;
import com.banking_system.bank.domain.Customer;
import com.banking_system.bank.domain.CustomerId;
import com.banking_system.bank.domain.Money;
import com.banking_system.bank.exception.CustomerException;
import com.banking_system.bank.exception.CustomerException.Code;
import com.banking_system.bank.repository.CustomerRepository;


public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }


    public Customer createCustomer(String fullName, String nationalId,
                                   String mobileNumber, Address address) {
        Customer candidate = Customer.register(fullName, nationalId, mobileNumber, address);
        if (customerRepository.existsByNationalId(candidate.getNationalId())) {
            throw new CustomerException(Code.DUPLICATE_NATIONAL_ID);
        }
        customerRepository.save(candidate);
        return candidate;
    }

    public Customer getCustomer(CustomerId customerId) {
        Money.requireNonNull(customerId);
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerException(Code.NOT_FOUND));
    }


    public Customer updateContactDetails(CustomerId customerId, String fullName, String nationalId,
                                         String mobileNumber, Address address) {
        Customer customer = getCustomer(customerId);

        if (fullName != null && !fullName.equals(customer.getFullName())) {
            throw new CustomerException(Code.NAME_IMMUTABLE);
        }
        if (nationalId != null && !nationalId.equals(customer.getNationalId())) {
            throw new CustomerException(Code.NATIONAL_ID_IMMUTABLE);
        }
        if (mobileNumber != null) {
            customer.changeMobileNumber(mobileNumber);
        }
        if (address != null) {
            customer.changeAddress(address);
        }

        customerRepository.save(customer);
        return customer;
    }
}