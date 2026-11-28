package com.mody.library.repository;

import com.mody.library.enums.LoanStatus;
import com.mody.library.model.Loan;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoanRepository
{
    void save(Loan loan);

    Optional<Loan> findById(UUID id);

    List<Loan> findAll();

    List<Loan> findByMemberId(UUID memberId);

    List<Loan> findByDueDate(LocalDate dueDate);

    Optional<Loan> findActiveByBookCopyId(UUID bookCopyId);

    List<Loan> findByStatus(LoanStatus status);

    List<Loan> findOverdueLoans(LocalDate referenceDate);

}
