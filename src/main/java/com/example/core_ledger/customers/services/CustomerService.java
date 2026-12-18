package com.example.core_ledger.customers.services;


import com.example.core_ledger.customers.entities.Customers;
import com.example.core_ledger.customers.repositories.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

private  final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public void saveCustomer(Customers customers) {
        customerRepository.save(customers);
    }
}
