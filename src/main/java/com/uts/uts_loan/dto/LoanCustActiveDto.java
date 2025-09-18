package com.uts.uts_loan.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanCustActiveDto {
    private Integer loanId;
    private Integer customerId;
    private String accountNumber;
    private String customerName;
    private int amount;
    private int remain;
    private LocalDate startDate;
    private LocalDate dueDate;
    private String status;
}
