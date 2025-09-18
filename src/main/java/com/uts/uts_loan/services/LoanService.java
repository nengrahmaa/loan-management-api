package com.uts.uts_loan.services;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.uts.uts_loan.dto.LoanAmountDto;
import com.uts.uts_loan.dto.LoanCustActiveDto;
import com.uts.uts_loan.dto.LoanDto;
import com.uts.uts_loan.dto.LoanHistoryDto;
import com.uts.uts_loan.dto.LoanRequestDto;
import com.uts.uts_loan.dto.LoanResponseDto;
import com.uts.uts_loan.dto.PageResponse;
import com.uts.uts_loan.dto.TotalLoanByCustomerTypeDto;
import com.uts.uts_loan.models.Loan;

public interface LoanService {
    PageResponse<LoanResponseDto> findAllLoan(Integer custId,
                                        String tenor,
                                        String status,
                                        Pageable pageable);
    Loan createLoan(LoanDto dto); 
    Loan updateLoan(int id, LoanRequestDto dto);
    void deleteLoan(int id); 
    List<LoanCustActiveDto> getActiveLoans();
    LoanAmountDto getTotalPaidAndUnpaidLoans();
    TotalLoanByCustomerTypeDto getTotalLoanByCustType(String customerType);
    List<LoanHistoryDto> getLoanHistoryByAccountNumber(String accountNumber);

}
