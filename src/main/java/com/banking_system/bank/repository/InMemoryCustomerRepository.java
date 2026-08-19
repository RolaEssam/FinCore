package com.banking_system.bank.repository;


import com.banking_system.bank.domain.Customer;
import com.banking_system.bank.domain.CustomerId;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;


public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<CustomerId, Customer> customersById = new ConcurrentHashMap<>();
    private final Map<String, CustomerId> customerIdByNationalId = new ConcurrentHashMap<>();

    @Override
    public void save(Customer customer) {
        customersById.put(customer.getCustomerId(), customer);
        customerIdByNationalId.put(customer.getNationalId(), customer.getCustomerId());
    }

    @Override
    public Optional<Customer> findById(CustomerId customerId) {
        return Optional.ofNullable(customersById.get(customerId));
    }

    @Override
    public boolean existsByNationalId(String nationalId) {
        return customerIdByNationalId.containsKey(nationalId);
    }
}