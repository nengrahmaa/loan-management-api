package com.uts.uts_loan.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import lombok.extern.slf4j.Slf4j;

import com.uts.uts_loan.dto.CustomerDto;
import com.uts.uts_loan.dto.CustomerRequestDto;
import com.uts.uts_loan.dto.PageResponse;
import com.uts.uts_loan.models.Customer;
import com.uts.uts_loan.repositories.CustomerRepository;
import com.uts.uts_loan.repositories.specification.CustomerSpecification;

@Service
@Slf4j
public class CustomerServiceImpl implements CustomerService {
    @Autowired
    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    List<Customer> Customers = new ArrayList<>();

    @Override
    public Customer createCustomer(CustomerDto dto) {
        log.info("Menerima request untuk membuat customer: {}", dto);

        if (dto.getAccountNumber().isEmpty() ||
                dto.getCustomerName().isEmpty() ||
                dto.getPhone().isEmpty() ||
                dto.getAddress().isEmpty() ||
                dto.getCustomerType().isEmpty()) {

            log.error("Gagal! Semua field harus diisi.");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gagal! Semua field harus diisi.");
        }

        if (!dto.getCustomerType().equalsIgnoreCase("basic") && !dto.getCustomerType().equalsIgnoreCase("priority")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Gagal! Invalid Customer type. Customer type seharusnya 'Basic' atau 'Priority'.");
        }

        Optional<Customer> existingCustomer = customerRepository.findByAccountNumber(dto.getAccountNumber());
        if (existingCustomer.isPresent()) {
            log.error("Gagal! Account Number {} sudah digunakan.", dto.getAccountNumber());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Gagal! Account Number sudah digunakan, tidak dapat menambahkan data.");
        }

        Customer newCustomer = mapToCustomer(dto);
        log.info("Customer baru yang akan disimpan: {}", newCustomer);

        return customerRepository.save(newCustomer);
    }

    @Override
    public void deleteCustomer(int id) {
        Optional<Customer> customer = customerRepository.findById(id);
        if (customer.isPresent()) {
            customerRepository.deleteById(id);
            log.info("Customer with id {} has been deleted", id);
        } else {
            log.info("Customer Id yang dicari: {}", id);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Data with ID " + id + " not found, cannot be removed");
        }
    }

    @Override
    public PageResponse<CustomerRequestDto> findAllCustomer(String accountNumber, String customerName,
            String customerType, Pageable pageable) {
        Specification<Customer> spec = Specification.where(null);

        if (accountNumber != null && !accountNumber.isEmpty()) {
            spec = spec.and(CustomerSpecification.equalAccountNumb(accountNumber));
        }

        if (customerName != null && !customerName.isEmpty()) {
            spec = spec.and(CustomerSpecification.containsCustomerName(customerName));
        }

        if (customerType != null && !customerType.isEmpty()) {
            spec = spec.and(CustomerSpecification.equalsCustomerType(customerType));
        }
        Page<Customer> CustomerPage = customerRepository.findAll(spec, pageable);
        return PageResponse.<CustomerRequestDto>builder()
                .page(pageable.getPageNumber())
                .size(pageable.getPageSize())
                .totalPage(CustomerPage.getTotalPages())
                .totalItem(CustomerPage.getTotalElements())
                .items(CustomerPage.stream()
                        .map(this::mapToCustomerDto)
                        .toList())

                .build();
    }

    @Override
    public Customer updateCustomer(int id, CustomerRequestDto dto) {
        if (!dto.getCustomerType().equalsIgnoreCase("basic") && !dto.getCustomerType().equalsIgnoreCase("priority")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Gagal! Invalid Customer type. Customer type seharusnya 'Basic' atau 'Priority'.");
        } else {
            Optional<Customer> Customer = customerRepository.findById(id);
            if (Customer.isPresent()) {
                Customer customerToUpdate = Customer.get();
                customerToUpdate.setCustomerId(id);
                customerToUpdate.setAccountNumber(dto.getAccountNumber());
                customerToUpdate.setCustomerName(dto.getCustomerName());
                customerToUpdate.setPhone(dto.getPhone());
                customerToUpdate.setAddress(dto.getAddress());
                customerToUpdate.setCustomerType(dto.getCustomerType());
                return customerRepository.save(customerToUpdate);
            } else {
                log.info("Customer Id yg di cari : {}", id);
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer Id tidak ditemukan");
            }
        }
    }

    public CustomerRequestDto mapToCustomerDto(Customer customer) {
        return CustomerRequestDto.builder()
                .customerId(customer.getCustomerId())
                .accountNumber(customer.getAccountNumber())
                .customerName(customer.getCustomerName())
                .phone(customer.getPhone())
                .address(customer.getAddress())
                .customerType(customer.getCustomerType())
                .build();
    }

    public Customer mapToCustomer(CustomerDto customer) {
        return Customer.builder()
                .accountNumber(customer.getAccountNumber())
                .customerName(customer.getCustomerName())
                .phone(customer.getPhone())
                .address(customer.getAddress())
                .customerType(customer.getCustomerType())
                .build();

    }

}
