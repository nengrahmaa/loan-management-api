package com.uts.uts_loan.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentResponseDto{
    private int paymentId;
    private int loanId; 
    private int amount;
    private LocalDate paymentDate;
    private String paymentMethod;

}
