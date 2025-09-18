package com.uts.uts_loan.controllers;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.uts.uts_loan.dto.LoanRequestDto;
import com.uts.uts_loan.dto.TotalLoanByCustomerTypeDto;
import com.uts.uts_loan.dto.GenericResponse;
import com.uts.uts_loan.dto.LoanAmountDto;
import com.uts.uts_loan.dto.LoanCustActiveDto;
import com.uts.uts_loan.dto.LoanDto;
import com.uts.uts_loan.dto.LoanHistoryDto;
import com.uts.uts_loan.models.Loan;
import com.uts.uts_loan.services.LoanService;

import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
public class LoanController {
    private final LoanService loanService;

    LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/loan")
    public ResponseEntity<GenericResponse<Object>> create(@RequestBody LoanDto dto) {
        try {
            log.info("Memproses request pembuatan Loan: {}", dto);
            Loan loan = loanService.createLoan(dto);
            return ResponseEntity.ok().body(GenericResponse
                    .builder()
                    .success(true)
                    .message("Berhasil menambah data")
                    .data(loan)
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

    @GetMapping("/loan")
    public ResponseEntity<GenericResponse<Object>> findAllWithFilter(@RequestParam int page,
            @RequestParam int size,
            @RequestParam(required = false) Integer customerId,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String status) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok().body(GenericResponse
                .builder()
                .success(true)
                .message("Berhasil menggambil data")
                .data(loanService.findAllLoan(customerId, customerName, status, pageable))
                .build());
    }

    @PutMapping("/loan/{id}")
    public ResponseEntity<Object> update(@PathVariable int id,
            @RequestBody LoanRequestDto dto) {
        Loan loan;
        try {
            loan = loanService.updateLoan(id, dto);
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
                .data(loan)
                .build());
    }

    @DeleteMapping("/loan/{id}")
    public ResponseEntity<Object> detele(@PathVariable int id) {
        try {
            loanService.deleteLoan(id);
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

    // no 4
    @GetMapping("/loan-active")
    public ResponseEntity<GenericResponse<List<LoanCustActiveDto>>> getActiveLoans() {
        try {
            log.info("Mengambil daftar pinjaman aktif");
            List<LoanCustActiveDto> activeLoans = loanService.getActiveLoans();
            return ResponseEntity.ok().body(GenericResponse
                    .<List<LoanCustActiveDto>>builder()
                    .success(true)
                    .message("Berhasil memuat data")
                    .data(activeLoans)
                    .build());
        } catch (ResponseStatusException ex) {
            return ResponseEntity.status(ex.getStatusCode()).body(GenericResponse
                    .<List<LoanCustActiveDto>>builder()
                    .success(false)
                    .message(ex.getReason())
                    .data(null)
                    .build());
        } catch (Exception ex) {
            log.error("Terjadi kesalahan pada sistem", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse
                    .<List<LoanCustActiveDto>>builder()
                    .success(false)
                    .message("Terjadi kesalahan pada server")
                    .data(null)
                    .build());
        }
    }

    // no 5
    @GetMapping("/loan-report")
    public ResponseEntity<GenericResponse<LoanAmountDto>> getTotalPaidAndUnpaidLoans() {
        try {
            log.info("Mengambil total pinjaman yang sudah dibayar dan belum dibayar");
            LoanAmountDto total = loanService.getTotalPaidAndUnpaidLoans();

            return ResponseEntity.ok().body(GenericResponse
                    .<LoanAmountDto>builder()
                    .success(true)
                    .message("Berhasil memuat data")
                    .data(total)
                    .build());
        } catch (ResponseStatusException ex) {
            return ResponseEntity.status(ex.getStatusCode()).body(GenericResponse
                    .<LoanAmountDto>builder()
                    .success(false)
                    .message(ex.getReason())
                    .data(null)
                    .build());
        } catch (Exception ex) {
            log.error("Terjadi kesalahan pada sistem", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse
                    .<LoanAmountDto>builder()
                    .success(false)
                    .message("Terjadi kesalahan pada server")
                    .data(null)
                    .build());
        }
    }

    // no 6
    @GetMapping("/loan-report-by-customer-type")
    public ResponseEntity<GenericResponse<TotalLoanByCustomerTypeDto>> getTotalLoanByCustomerType(
            @RequestParam String customerType) {
        try {
            log.info("Mengambil total pinjaman berdasarkan customer type: {}", customerType);
            TotalLoanByCustomerTypeDto totalLoan = loanService.getTotalLoanByCustType(customerType);

            return ResponseEntity.ok().body(GenericResponse
                    .<TotalLoanByCustomerTypeDto>builder()
                    .success(true)
                    .message("Berhasil memuat data")
                    .data(totalLoan)
                    .build());
        } catch (ResponseStatusException ex) {
            return ResponseEntity.status(ex.getStatusCode()).body(GenericResponse
                    .<TotalLoanByCustomerTypeDto>builder()
                    .success(false)
                    .message(ex.getReason())
                    .data(null)
                    .build());
        } catch (Exception ex) {
            log.error("Terjadi kesalahan pada sistem", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse
                    .<TotalLoanByCustomerTypeDto>builder()
                    .success(false)
                    .message("Terjadi kesalahan pada server")
                    .data(null)
                    .build());
        }
    }

    // No 7
    @GetMapping("/personal-loan-history")
    public ResponseEntity<GenericResponse<List<LoanHistoryDto>>> getPersonalLoanHistory(
            @RequestParam String accountNumber) {
        try {
            log.info("Mengambil riwayat pinjaman untuk accountNumber: {}", accountNumber);
            List<LoanHistoryDto> loanHistory = loanService.getLoanHistoryByAccountNumber(accountNumber);

            return ResponseEntity.ok().body(GenericResponse
                    .<List<LoanHistoryDto>>builder()
                    .success(true)
                    .message("Berhasil memuat data")
                    .data(loanHistory)
                    .build());
        } catch (ResponseStatusException ex) {
            return ResponseEntity.status(ex.getStatusCode()).body(GenericResponse
                    .<List<LoanHistoryDto>>builder()
                    .success(false)
                    .message(ex.getReason())
                    .data(null)
                    .build());
        } catch (Exception ex) {
            log.error("Terjadi kesalahan pada sistem", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse
                    .<List<LoanHistoryDto>>builder()
                    .success(false)
                    .message("Terjadi kesalahan pada server")
                    .data(null)
                    .build());
        }
    }
}
