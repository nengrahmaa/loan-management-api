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
public class PaymentHistoryDto {
    private int paymentId;
    private int amount;
    private LocalDate paymentDate;
    private String paymentMethod;
}
