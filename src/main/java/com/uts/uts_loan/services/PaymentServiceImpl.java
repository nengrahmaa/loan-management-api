package com.uts.uts_loan.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.uts.uts_loan.dto.PageResponse;
import com.uts.uts_loan.dto.PaymentDto;
import com.uts.uts_loan.dto.PaymentRequestDto;
import com.uts.uts_loan.dto.PaymentResponseDto;
import com.uts.uts_loan.models.Loan;
import com.uts.uts_loan.models.Payment;
import com.uts.uts_loan.repositories.LoanRepository;
import com.uts.uts_loan.repositories.PaymentRepository;
import com.uts.uts_loan.repositories.specification.PaymentSpecification;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final LoanRepository loanRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository, LoanRepository loanRepository) {
        this.paymentRepository = paymentRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    public void deletePayment(int id) {
        Optional<Payment> payment = paymentRepository.findById(id);
        if (payment.isPresent()) {
            paymentRepository.deleteById(id);
            log.info("Payment dengan ID {} telah dihapus", id);
        } else {
            log.error("Payment ID {} tidak ditemukan, tidak bisa dihapus", id);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Data dengan ID " + id + " tidak ditemukan, tidak bisa dihapus");
        }
    }

    @Override
    public Payment createPayment(PaymentDto dto) {
        log.info("Menerima request untuk membuat pembayaran: {}", dto);

        if (dto.getLoanId() <= 0 || dto.getAmount() <= 0 || dto.getPaymentDate() == null
                || dto.getPaymentMethod() == null) {
            log.error("Gagal! Semua field harus diisi dengan nilai valid.");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Gagal! Semua field harus diisi dengan nilai valid.");
        }

        Optional<Loan> loanOpt = loanRepository.findById(dto.getLoanId());
        if (loanOpt.isEmpty()) {
            log.error("Gagal! Loan dengan ID {} tidak ditemukan.", dto.getLoanId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Loan dengan ID " + dto.getLoanId() + " tidak ditemukan.");
        }

        Loan loan = loanOpt.get();

        if (dto.getPaymentDate().isBefore(loan.getStartDate())) {
            log.error("Gagal! Payment date tidak boleh lebih kecil dari start date loan.");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Payment date tidak boleh lebih kecil dari start date loan.");
        }

        List<String> validPaymentMethods = List.of("credit card", "bank transfer", "e-wallet");
        if (!validPaymentMethods.contains(dto.getPaymentMethod().toLowerCase())) {
            log.error("Gagal! Payment method {} tidak valid.", dto.getPaymentMethod());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Payment method hanya boleh: Credit Card, Bank Transfer, atau E-Wallet.");
        }

        if (dto.getAmount() > loan.getRemain()) {
            log.error("Gagal! Jumlah pembayaran melebihi sisa pinjaman.");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Jumlah pembayaran melebihi sisa pinjaman.");
        }

        Payment payment = mapToPayment(dto, loan);

        paymentRepository.save(payment);

        int newRemain = loan.getRemain() - dto.getAmount();
        loan.setRemain(newRemain);

        String newStatus = determineLoanStatus(loan.getDueDate(), newRemain);
        loan.setStatus(newStatus);

        loanRepository.save(loan);

        log.info("Pembayaran berhasil disimpan untuk Loan ID {} dengan jumlah {}.", dto.getLoanId(), dto.getAmount());

        return payment;
    }

    public Payment mapToPayment(PaymentDto dto, Loan loan) {
        return Payment.builder()
                .loan(loan)
                .amount(dto.getAmount())
                .paymentDate(dto.getPaymentDate())
                .paymentMethod(dto.getPaymentMethod())
                .build();
    }

    private String determineLoanStatus(LocalDate dueDate, int remain) {
        LocalDate today = LocalDate.now();

        if (remain == 0) {
            return "Completed";
        } else if (today.isAfter(dueDate)) {
            return "Overdue";
        } else {
            return "Active";
        }
    }

    @Override
    public Payment updatePayment(int id, PaymentRequestDto dto) {
        if (dto.getAmount() <= 0 || dto.getPaymentDate() == null || dto.getPaymentMethod() == null
                || dto.getPaymentMethod().isEmpty()) {
            log.error("Gagal! Semua field harus diisi dan harus bernilai valid.");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Gagal! Semua field harus diisi dan harus bernilai valid.");
        }

        Optional<Payment> paymentOpt = paymentRepository.findById(id);
        if (paymentOpt.isEmpty()) {
            log.warn("Gagal! Payment Id {} tidak ditemukan.", id);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gagal! Payment Id tidak ditemukan.");
        }

        Payment paymentToUpdate = paymentOpt.get();
        Loan loan = paymentToUpdate.getLoan();

        if (loan == null) {
            log.warn("Gagal! Loan tidak ditemukan untuk Payment Id {}.", id);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gagal! Loan terkait tidak ditemukan.");
        }

        if (dto.getPaymentDate().isBefore(loan.getStartDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Gagal! Tanggal pembayaran tidak boleh sebelum tanggal mulai pinjaman.");
        }

        int previousAmount = paymentToUpdate.getAmount();
        int newAmount = dto.getAmount();

        int amountDifference = newAmount - previousAmount;
        int newRemain = loan.getRemain() - amountDifference;

        if (newRemain < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Gagal! Jumlah pembayaran melebihi sisa pinjaman.");
        }

        paymentToUpdate.setAmount(newAmount);
        paymentToUpdate.setPaymentDate(dto.getPaymentDate());
        paymentToUpdate.setPaymentMethod(dto.getPaymentMethod());

        loan.setRemain(newRemain);
        loan.setStatus(determineLoanStatus(loan.getDueDate(), loan.getRemain()));

        loanRepository.save(loan);
        Payment updatedPayment = paymentRepository.save(paymentToUpdate);

        log.info("Payment Id {} berhasil diperbarui. Loan Id {} new remain: {}", id, loan.getLoanId(), newRemain);

        return updatedPayment;
    }

    @Override
    public PageResponse<PaymentResponseDto> findAllPayment(Integer loanId, LocalDate paymentDate, String paymentMethod,
            Pageable pageable) {
        Specification<Payment> spec = Specification.where(null);

        if (loanId != null && loanId > 0) {
            spec = spec.and(PaymentSpecification.equalLoanId(loanId));
        }

        if (paymentDate != null) {
            spec = spec.and(PaymentSpecification.equalPaymentDate(paymentDate));
        }

        if (paymentMethod != null) {
            spec = spec.and(PaymentSpecification.equalPaymentMethod(paymentMethod));
        }

        Page<Payment> payPage = paymentRepository.findAll(spec, pageable);
        return PageResponse.<PaymentResponseDto>builder()
                .page(pageable.getPageNumber())
                .size(pageable.getPageSize())
                .totalPage(payPage.getTotalPages())
                .totalItem(payPage.getTotalElements())
                .items(payPage.stream()
                        .map(this::mapToPaymentResponseDto)
                        .toList())
                .build();
    }

    public PaymentResponseDto mapToPaymentResponseDto(Payment pay) {
        return PaymentResponseDto.builder()
                .paymentId(pay.getPaymentId())
                .loanId(pay.getLoan().getLoanId())
                .amount(pay.getAmount())
                .paymentDate(pay.getPaymentDate())
                .paymentMethod(pay.getPaymentMethod())
                .build();
    }

}
