package com.uts.uts_loan.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TotalLoanByCustomerTypeDto {
    private String customerType;
    private long totalPaid;
    private long totalUnpaid;
}
