package com.uts.uts_loan.repositories.specification;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.uts.uts_loan.models.Payment;

public class PaymentSpecification {
    public static Specification<Payment> equalLoanId(Integer loanId) {
        return (root, query, builder) ->
            loanId == null ? null : builder.equal(root.get("loan").get("id"), loanId);
    }

    public static Specification<Payment> equalPaymentDate(LocalDate paymentDate) {
        return (root, query, builder) ->
            paymentDate == null ? null : builder.equal(root.get("paymentDate"), paymentDate);
    }

    public static Specification<Payment> equalPaymentMethod(String paymentMethod) {
        return (root, query, builder) ->
            (paymentMethod == null || paymentMethod.isEmpty()) ? null : builder.equal(root.get("paymentMethod"), paymentMethod);
    }

}
