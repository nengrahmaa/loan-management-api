package com.uts.uts_loan.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

import com.uts.uts_loan.models.Customer;

public interface CustomerRepository extends JpaRepository<Customer,Integer>{
    Optional<Customer> findByAccountNumber(String accountNumber);
    Page<Customer> findAll(Specification<Customer>spec,Pageable pageable);
    boolean existsByAccountNumber(String accountNumber);

}