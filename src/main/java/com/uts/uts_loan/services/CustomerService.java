package com.uts.uts_loan.services;


import org.springframework.data.domain.Pageable;

import com.uts.uts_loan.dto.CustomerDto;
import com.uts.uts_loan.dto.CustomerRequestDto;
import com.uts.uts_loan.dto.PageResponse;
import com.uts.uts_loan.models.Customer;

public interface CustomerService {
    PageResponse<CustomerRequestDto> findAllCustomer(String accNumb,
                                        String name,
                                        String type,
                                        Pageable pageable);
    Customer createCustomer(CustomerDto dto); 
    Customer updateCustomer(int id, CustomerRequestDto dto);
    void deleteCustomer(int id);   

}
