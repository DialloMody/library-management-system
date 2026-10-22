package com.mody.library.controller;

import com.mody.library.controller.dto.BorrowBookRequest;
import com.mody.library.controller.dto.LoanResponse;
import com.mody.library.model.Loan;
import com.mody.library.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @PostMapping
    public ResponseEntity<LoanResponse> borrowBook(@Valid @RequestBody BorrowBookRequest request)
    {
        Loan loan = libraryService.borrowBook(
                request.memberId(),
                request.isbn()
        );

        LoanResponse response = new LoanResponse(
                loan.getId(),
                loan.getMember().getId(),
                loan.getBookCopy().getId(),
                loan.getBookCopy().getBook().getIsbn(),
                loan.getBorrowedAt(),
                loan.getDueDate(),
                loan.getReturnedAt(),
                loan.getStatus()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/{loanId}/return")
    public ResponseEntity<LoanResponse> returnBook(@PathVariable("loanId") UUID loanId)
    {
        libraryService.returnBook(loanId);
        return ResponseEntity.noContent().build();
    }
}
