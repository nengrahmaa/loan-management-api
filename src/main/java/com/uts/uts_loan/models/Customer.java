package com.uts.uts_loan.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="customer")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  
    @Column(name="customer_id",nullable = false,unique = true)
    private int customerId;

    @Column(name="account_number", length = 20)
    private String accountNumber;

    @Column(name="customer_name",nullable = false,length = 100)
    private String customerName;
    
    @Column(name="phone",nullable = false,length = 15)
    private String phone;

    @Column(name="address",nullable = false,length = 1000)
    private String address;

    @Column(name="customer_type",nullable = false)
    private String customerType;

}
