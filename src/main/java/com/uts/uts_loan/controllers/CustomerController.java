package com.uts.uts_loan.controllers;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.uts.uts_loan.dto.CustomerDto;
import com.uts.uts_loan.dto.CustomerRequestDto;
import com.uts.uts_loan.dto.GenericResponse;
import com.uts.uts_loan.models.Customer;
import com.uts.uts_loan.services.CustomerService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/customer")
@Slf4j
public class CustomerController {
    private final CustomerService customerService;

    CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<GenericResponse<Object>> findAllWithFilter(@RequestParam int page,
            @RequestParam int size,
            @RequestParam(required = false) String accountNumber,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String customerType) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok().body(GenericResponse
                .builder()
                .success(true)
                .message("Berhasil menggambil data")
                .data(customerService.findAllCustomer(accountNumber, customerName, customerType, pageable))
                .build());
    }

    @PostMapping
    public ResponseEntity<GenericResponse<Object>> create(@RequestBody CustomerDto dto) {
        try {
            log.info("Memproses request pembuatan customer: {}", dto);
            Customer cust = customerService.createCustomer(dto);
            return ResponseEntity.ok().body(GenericResponse
                    .builder()
                    .success(true)
                    .message("Berhasil menambah data")
                    .data(cust)
                    .build());
        } catch (ResponseStatusException ex) {
            log.error("Validasi gagal: {}", ex.getReason());
            return ResponseEntity.status(ex.getStatusCode()).body(GenericResponse
                    .builder()
                    .success(false)
                    .message(ex.getReason())
                    .data(null)
                    .build());
        } catch (Exception ex) {
            log.error("Terjadi kesalahan tidak terduga", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse
                    .builder()
                    .success(false)
                    .message("Terjadi kesalahan pada server")
                    .data(null)
                    .build());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable int id,
            @RequestBody CustomerRequestDto dto) {
        Customer cust;
        try {
            cust = customerService.updateCustomer(id, dto);
        } catch (ResponseStatusException ex) {
            ex.printStackTrace();
            return ResponseEntity.status(ex.getStatusCode()).body(GenericResponse.builder()
                    .success(false)
                    .message(ex.getReason())
                    .data(null)
                    .build());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(GenericResponse.builder()
                    .success(false)
                    .message("Terjadi kesalahan di sistem internal")
                    .data(null)
                    .build());
        }

        return ResponseEntity.ok().body(GenericResponse
                .builder()
                .success(true)
                .message("Berhasil mengubah data")
                .data(cust)
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> detele(@PathVariable int id) {
        try {
            customerService.deleteCustomer(id);
        } catch (ResponseStatusException ex) {
            ex.printStackTrace();
            return ResponseEntity.status(ex.getStatusCode()).body(GenericResponse.builder()
                    .success(false)
                    .message(ex.getReason())
                    .data(null)
                    .build());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(GenericResponse.builder()
                    .success(false)
                    .message("Terjadi kesalahan di sistem internal")
                    .data(null)
                    .build());
        }

        return ResponseEntity.ok().body(GenericResponse
                .builder()
                .success(true)
                .message("Berhasil menghapus data")
                .data(null)
                .build());
    }

}
