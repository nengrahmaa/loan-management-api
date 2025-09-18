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
public class LoanResponseDto {
    private int loanId;
    private int customerId;
    private int amount;
    private int remain;
    private LocalDate startDate;
    private LocalDate dueDate;
    private String tenor;
    private String status;
}
