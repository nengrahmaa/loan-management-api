package com.uts.uts_loan.controllers;

import java.time.LocalDate;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.uts.uts_loan.dto.PaymentDto;
import com.uts.uts_loan.dto.PaymentRequestDto;
import com.uts.uts_loan.dto.GenericResponse;
import com.uts.uts_loan.models.Payment;
import com.uts.uts_loan.services.PaymentService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/payment")
@Slf4j
public class PaymentController {
    private final PaymentService paymentService;

    PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<GenericResponse<Object>> create(@RequestBody PaymentDto dto) {
        try {
            log.info("Memproses request pembuatan Loan: {}", dto);
            Payment payment = paymentService.createPayment(dto);
            return ResponseEntity.ok().body(GenericResponse
                    .builder()
                    .success(true)
                    .message("Berhasil menambah data")
                    .data(payment)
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

    @GetMapping
    public ResponseEntity<GenericResponse<Object>> findAllWithFilter(@RequestParam int page,
            @RequestParam int size,
            @RequestParam(required = false) Integer loanId,
            @RequestParam(required = false) LocalDate paymentDate,
            @RequestParam(required = false) String paymentMethod) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok().body(GenericResponse
                .builder()
                .success(true)
                .message("Berhasil menggambil data")
                .data(paymentService.findAllPayment(loanId, paymentDate, paymentMethod, pageable))
                .build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable int id,
            @RequestBody PaymentRequestDto dto) {
        Payment pay;
        try {
            pay = paymentService.updatePayment(id, dto);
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
                .data(pay)
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> detele(@PathVariable int id) {
        try {
            paymentService.deletePayment(id);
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
