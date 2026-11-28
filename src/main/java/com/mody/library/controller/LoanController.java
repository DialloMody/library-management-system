package com.mody.library.controller;

import com.mody.library.controller.dto.BorrowBookRequest;
import com.mody.library.controller.dto.LoanResponse;
import com.mody.library.enums.LoanStatus;
import com.mody.library.model.Loan;
import com.mody.library.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/loans")
public class LoanController
{
    private final LibraryService libraryService;

    public LoanController(LibraryService libraryService)
    {
        this.libraryService = libraryService;
    }

    @GetMapping("/{loanId}")
    public ResponseEntity<LoanResponse> findLoanById(
            @PathVariable UUID loanId )
    {
        return libraryService.findLoanById(loanId)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<LoanResponse>> findAllLoans()
    {
        List<LoanResponse> responses = libraryService.findAllLoans()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<LoanResponse>> findLoansByMemberId(
            @PathVariable UUID memberId )
    {
        List<LoanResponse> responses = libraryService
                .findLoansByMemberId(memberId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<LoanResponse>> findLoansByStatus(@PathVariable LoanStatus status)
    {
        List<LoanResponse> responses = libraryService.findLoansByStatus(status)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/due-date/{dueDate}")
    public ResponseEntity<List<LoanResponse>> findLoansByDueDate(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dueDate )
    {
        List<LoanResponse> responses = libraryService.findLoansByDueDate(dueDate)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<LoanResponse> borrowBook(@Valid @RequestBody BorrowBookRequest request)
    {
        Loan loan = libraryService.borrowBook(
                request.memberId(),
                request.isbn()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(loan));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<LoanResponse>> findOverdueLoans()
    {
        List<LoanResponse> responses = libraryService.findOverdueLoans()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @PostMapping("/{loanId}/return")
    public ResponseEntity<LoanResponse> returnBook(@PathVariable("loanId") UUID loanId)
    {
        libraryService.returnBook(loanId);
        return ResponseEntity.noContent().build();
    }

    private LoanResponse toResponse(Loan loan)
    {
        return new LoanResponse(
                loan.getId(),
                loan.getMember().getId(),
                loan.getBookCopy().getId(),
                loan.getBookCopy().getBook().getIsbn(),
                loan.getBorrowedAt(),
                loan.getDueDate(),
                loan.getReturnedAt(),
                loan.getStatus()
        );
    }
}
