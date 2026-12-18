package com.example.core_ledger.customers.repositories;

import com.example.core_ledger.customers.entities.Customers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface CustomerRepository extends JpaRepository<Customers,String> {
}
