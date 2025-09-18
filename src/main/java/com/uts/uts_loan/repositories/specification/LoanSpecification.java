package com.uts.uts_loan.repositories.specification;

import org.springframework.data.jpa.domain.Specification;

import com.uts.uts_loan.models.Loan;

public class LoanSpecification {
    
    public static Specification<Loan> equalCustomerId(Integer customerId) {
        return (root, query, builder) ->
            customerId == null ? null : builder.equal(root.get("customer").get("customerId"), customerId);
    }

    public static Specification<Loan> equalTenor(String tenor) {
        return (root, query, builder) ->
            (tenor == null || tenor.isEmpty()) ? null : builder.equal(root.get("tenor"), tenor);
    }

    public static Specification<Loan> equalStatus(String status) {
        return (root, query, builder) ->
            (status == null || status.isEmpty()) ? null : builder.equal(root.get("status"), status);
    }

    public static Specification<Loan> equalAccountNumber(String accountNumber) {
        return (root, query, builder) ->
            (accountNumber == null || accountNumber.isEmpty()) ? null : builder.equal(root.get("customer").get("accountNumber"), accountNumber);
    }

    public static Specification<Loan> equalCustomerType(String customerType) {
        return (root, query, builder) ->
            (customerType == null || customerType.isEmpty()) ? null : builder.equal(root.get("customer").get("customerType"), customerType);
    }
}