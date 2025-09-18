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

import lombok.extern.slf4j.Slf4j;

import com.uts.uts_loan.dto.LoanAmountDto;
import com.uts.uts_loan.dto.LoanCustActiveDto;
import com.uts.uts_loan.dto.LoanDto;
import com.uts.uts_loan.dto.LoanHistoryDto;
import com.uts.uts_loan.dto.LoanRequestDto;
import com.uts.uts_loan.dto.LoanResponseDto;
import com.uts.uts_loan.dto.PageResponse;
import com.uts.uts_loan.dto.PaymentHistoryDto;
import com.uts.uts_loan.dto.TotalLoanByCustomerTypeDto;
import com.uts.uts_loan.models.Customer;
import com.uts.uts_loan.models.Loan;
import com.uts.uts_loan.models.Payment;
import com.uts.uts_loan.repositories.CustomerRepository;
import com.uts.uts_loan.repositories.LoanRepository;
import com.uts.uts_loan.repositories.PaymentRepository;
import com.uts.uts_loan.repositories.specification.LoanSpecification;

@Service
@Slf4j
public class LoanServiceImpl implements LoanService {
    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository; 
    private final PaymentRepository paymentRepository; 

    public LoanServiceImpl(LoanRepository loanRepository, CustomerRepository customerRepository,
            PaymentRepository paymentRepository) {
        this.loanRepository = loanRepository;
        this.paymentRepository = paymentRepository;
        this.customerRepository = customerRepository; 
    }

    @Override
    public Loan createLoan(LoanDto dto) {
        log.info("Menerima request untuk membuat data loan: {}", dto);

        if (dto.getCustomerId() <= 0 || dto.getAmount() <= 0 || dto.getTenor().isEmpty()) {
            log.error("Gagal! Semua field harus diisi dan harus bernilai valid.");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Gagal! Semua field harus diisi dan harus bernilai valid.");
        }

        Optional<Customer> customerOpt = customerRepository.findById(dto.getCustomerId());
        if (customerOpt.isEmpty()) {
            log.error("Gagal! Customer dengan ID {} tidak ditemukan.", dto.getCustomerId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Gagal! Customer dengan ID " + dto.getCustomerId() + " tidak ditemukan.");
        }

        Customer customer = customerOpt.get();

        Loan loan = mapToLoan(dto, customer);

        return loanRepository.save(loan);
    }

    @Override
    public void deleteLoan(int id) {
        Optional<Loan> loan = loanRepository.findById(id);
        if (loan.isPresent()) {
            loanRepository.deleteById(id);
            log.info("Loan dengan id {} sudah dihapus", id);
        } else {
            log.info("Loan Id yang dicari: {}", id);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Data dengan ID " + id + " tidak ditemukan, tidak bisa dihapus");
        }
    }

    @Override
    public PageResponse<LoanResponseDto> findAllLoan(Integer customerId, String customerName, String status,
            Pageable pageable) {
        Specification<Loan> spec = Specification.where(null);

        if (customerId != null && customerId > 0) {
            spec = spec.and(LoanSpecification.equalCustomerId(customerId));
        }

        if (customerName != null && !customerName.isEmpty()) {
            spec = spec.and(LoanSpecification.equalTenor(customerName));
        }

        if (status != null) {
            spec = spec.and(LoanSpecification.equalStatus(status));
        }

        Page<Loan> loanPage = loanRepository.findAll(spec, pageable);
        return PageResponse.<LoanResponseDto>builder()
                .page(pageable.getPageNumber())
                .size(pageable.getPageSize())
                .totalPage(loanPage.getTotalPages())
                .totalItem(loanPage.getTotalElements())
                .items(loanPage.stream()
                        .map(this::mapToLoanResponseDto)
                        .toList())
                .build();
    }

    @Override
    public Loan updateLoan(int id, LoanRequestDto dto) {
        Optional<Loan> loanOpt = loanRepository.findById(id);
        if (loanOpt.isEmpty()) {
            log.warn("Gagal! Loan ID {} tidak ditemukan.", id);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gagal! Loan ID tidak ditemukan.");
        }

        Loan existingLoan = loanOpt.get();

        if (dto.getAmount() <= 0 || dto.getTenor() == null || dto.getTenor().isEmpty()) {
            log.error("Gagal! Semua field harus diisi dan harus bernilai valid.");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Gagal! Semua field harus diisi dan harus bernilai valid.");
        }

        LocalDate newDueDate = calculateDueDate(existingLoan.getStartDate(), dto.getTenor());

        int totalPayment = paymentRepository.getTotalAmountByLoanId(id);
        int newRemain = dto.getAmount() - totalPayment;

        existingLoan.setAmount(dto.getAmount());
        existingLoan.setRemain(Math.max(newRemain, 0)); 
        existingLoan.setTenor(dto.getTenor());
        existingLoan.setDueDate(newDueDate);
        existingLoan.setStatus(upLoanStatus(newDueDate, newRemain));

        Loan updatedLoan = loanRepository.save(existingLoan);

        log.info("Loan ID {} berhasil diperbarui.", id);

        return updatedLoan;
    }

    private LocalDate calculateDueDate(LocalDate startDate, String tenor) {
        int monthsToAdd;
        try {
            monthsToAdd = Integer.parseInt(tenor.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            log.error("Gagal! Format tenor tidak valid.");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gagal! Format tenor tidak valid.");
        }
        return startDate.plusMonths(monthsToAdd);
    }

    private String upLoanStatus(LocalDate dueDate, int remain) {
        LocalDate today = LocalDate.now();

        if (remain == 0) {
            return "Completed";
        } else if (today.isAfter(dueDate)) {
            return "Overdue";
        } else {
            return "Active";
        }
    }

    public LoanResponseDto mapToLoanResponseDto(Loan loan) {
        return LoanResponseDto.builder()
                .loanId(loan.getLoanId())
                .customerId(loan.getCustomer().getCustomerId())
                .amount(loan.getAmount())
                .remain(loan.getRemain())
                .startDate(loan.getStartDate())
                .dueDate(loan.getDueDate())
                .tenor(loan.getTenor())
                .status(loan.getStatus())
                .build();
    }

    public Loan mapToLoan(LoanDto loanDto, Customer customer) {
        if (loanDto.getAmount() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gagal! Amount harus lebih dari 0.");
        }

        LocalDate startDate = LocalDate.now();
        LocalDate dueDate = startDate.plusMonths(extractTenor(loanDto.getTenor()));

        return Loan.builder()
                .customer(customer)
                .amount(loanDto.getAmount())
                .remain(loanDto.getAmount())
                .startDate(startDate)
                .dueDate(dueDate)
                .tenor(loanDto.getTenor())
                .status("Active")
                .build();
    }

    private int extractTenor(String tenor) {
        try {
            return Integer.parseInt(tenor.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    // no 4 menampilkan daftar pinjaman yang masih active
    @Override
    public List<LoanCustActiveDto> getActiveLoans() {
        Specification<Loan> spec = LoanSpecification.equalStatus("active");
        List<Loan> activeLoans = loanRepository.findAll(spec);

        if (activeLoans.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tidak ada pinjaman aktif.");
        }

        return activeLoans.stream()
                .map(this::mapToLoanCustActiveDto)
                .toList();
    }

    private LoanCustActiveDto mapToLoanCustActiveDto(Loan loan) {
        return LoanCustActiveDto.builder()
                .loanId(loan.getLoanId())
                .accountNumber(loan.getCustomer().getAccountNumber())
                .customerId(loan.getCustomer().getCustomerId()) 
                .customerName(loan.getCustomer().getCustomerName()) 
                .amount(loan.getAmount())
                .remain(loan.getRemain())
                .startDate(loan.getStartDate())
                .dueDate(loan.getDueDate())
                .status(loan.getStatus())
                .build();
    }

    // No 5 menghitung total amount pinjaman yang sudah dibayar dan belum dibayar
    @Override
    public LoanAmountDto getTotalPaidAndUnpaidLoans() {
        List<Loan> allLoans = loanRepository.findAll();

        long totalPaid = allLoans.stream()
                .mapToLong(Loan::getAmount)
                .sum();
        long totalUnpaid = allLoans.stream()
                .mapToLong(Loan::getRemain)
                .sum();

        LoanAmountDto loan = new LoanAmountDto(totalPaid, totalUnpaid);

        return loan;
    }

    // No 6 menghitung total amount pinjaman yang sudah dibayar dan belum dibayar berdasarkan customer type
    public TotalLoanByCustomerTypeDto getTotalLoanByCustType(String customerType) {

        if (!customerType.equalsIgnoreCase("basic") && !customerType.equalsIgnoreCase("priority")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipe customer tidak valid.");
        }

        Specification<Loan> spec = LoanSpecification.equalCustomerType(customerType);
        List<Loan> loans = loanRepository.findAll(spec);

        if (loans.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tidak ada pinjaman untuk tipe customer ini.");
        }

        long totalPaid = loans.stream()
                .mapToLong(loan -> loan.getAmount() - loan.getRemain()).sum();
        long totalUnpaid = loans.stream()
                .mapToLong(Loan::getRemain).sum();

        return new TotalLoanByCustomerTypeDto(customerType, totalPaid, totalUnpaid);
    }

    // no 7  menampilkan riwayat pinjaman dari seorang nasabah beserta riwayat pembayaran nya
    @Override
    public List<LoanHistoryDto> getLoanHistoryByAccountNumber(String accountNumber) {
        boolean customerExists = customerRepository.existsByAccountNumber(accountNumber);
        if (!customerExists) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nomor akun tidak terdaftar.");
        }

        Specification<Loan> spec = Specification
                .where(LoanSpecification.equalAccountNumber(accountNumber))
                .and(LoanSpecification.equalStatus("completed"));

        List<Loan> loans = loanRepository.findAll(spec);

        if (loans.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tidak ada riwayat pinjaman yang telah selesai.");
        }

        return loans.stream()
                .map(this::mapToLoanHistoryDto)
                .toList();
    }

    private LoanHistoryDto mapToLoanHistoryDto(Loan loan) {
        List<Payment> payments = paymentRepository.findByLoan_LoanId(loan.getLoanId());

        List<PaymentHistoryDto> paymentHistory = payments.stream()
                .map(payment -> PaymentHistoryDto.builder()
                        .paymentId(payment.getPaymentId())
                        .amount(payment.getAmount())
                        .paymentDate(payment.getPaymentDate())
                        .paymentMethod(payment.getPaymentMethod())
                        .build())
                .toList();

        return LoanHistoryDto.builder()
                .loanId(loan.getLoanId())
                .amount(loan.getAmount())
                .remain(loan.getRemain())
                .startDate(loan.getStartDate())
                .dueDate(loan.getDueDate())
                .tenor(loan.getTenor())
                .status(loan.getStatus())
                .paymentHistory(paymentHistory)
                .build();
    }

}
