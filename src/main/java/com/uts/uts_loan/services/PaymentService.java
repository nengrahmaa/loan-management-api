package com.uts.uts_loan.services;

import java.time.LocalDate;

import org.springframework.data.domain.Pageable;

import com.uts.uts_loan.dto.PageResponse;
import com.uts.uts_loan.dto.PaymentDto;
import com.uts.uts_loan.dto.PaymentRequestDto;
import com.uts.uts_loan.dto.PaymentResponseDto;
import com.uts.uts_loan.models.Payment;

public interface PaymentService {
    PageResponse<PaymentResponseDto> findAllPayment(Integer loanId,
                                        LocalDate paymDate,
                                        String paymMethod,
                                        Pageable pageable);
    Payment createPayment(PaymentDto dto); 
    Payment updatePayment(int id, PaymentRequestDto dto);
    void deletePayment(int id); 
}
