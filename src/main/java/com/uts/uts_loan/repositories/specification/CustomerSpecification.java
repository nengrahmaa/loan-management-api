package com.uts.uts_loan.repositories.specification;

import org.springframework.data.jpa.domain.Specification;

import com.uts.uts_loan.models.Customer;

public class CustomerSpecification {
        public static Specification<Customer> equalAccountNumb(String accNumb){
        return(root,query,builder)->
        accNumb == null ? null : builder.equal(root.get("accountNumber"), accNumb );
    }

    public static Specification<Customer> containsCustomerName(String customerName) {
        return (root, query, builder) ->
            customerName == null ? null : builder.like(root.get("customerName"), "%" + customerName + "%");
    }

    public static Specification<Customer> equalsCustomerType(String customerType) {
        return (root, query, builder) ->
            customerType == null ? null : builder.equal(root.get("customerType"), customerType);
    }
}
