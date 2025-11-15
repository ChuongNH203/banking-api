package com.example.banking_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.banking_api.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    long countByCity(String city);
}
