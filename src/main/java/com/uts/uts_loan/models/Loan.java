package com.uts.uts_loan.models;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="loan")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  
    @Column(name="loan_id",nullable = false,unique = true)
    private int loanId;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @Column(name="amount",nullable = false, length = 20)
    private int amount;

    @Column(name="remain",nullable = false,length = 20)
    private int remain;
    
    @Column(name="start_date",columnDefinition = "DATE")
    private LocalDate startDate;

    @Column(name="due_date",columnDefinition = "DATE")
    private LocalDate dueDate;

    @Column(name="tenor")
    private String tenor;

    @Column(name="status", length = 15)
    private String status;
}
