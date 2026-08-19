package com.banking_system.bank.repository;


import com.banking_system.bank.domain.Customer;
import com.banking_system.bank.domain.CustomerId;

import java.util.Optional;

public interface CustomerRepository {

    void save(Customer customer);

    Optional<Customer> findById(CustomerId customerId);

    boolean existsByNationalId(String nationalId);
}