package com.uts.uts_loan.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.uts.uts_loan.models.Loan;

public interface LoanRepository extends JpaRepository<Loan,Integer>, JpaSpecificationExecutor<Loan> {
}
