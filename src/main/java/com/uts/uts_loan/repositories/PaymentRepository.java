package com.uts.uts_loan.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.uts.uts_loan.models.Payment;

public interface PaymentRepository extends JpaRepository<Payment,Integer> {
    List<Payment> findByLoan_LoanId(int loanId);
    Page<Payment> findAll(Specification<Payment>spec,Pageable pageable);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.loan.id = :loanId")
    int getTotalAmountByLoanId(@Param("loanId") int loanId);

}

