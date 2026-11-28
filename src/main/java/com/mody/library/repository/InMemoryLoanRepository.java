package com.mody.library.repository;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.enums.LoanStatus;
import com.mody.library.model.Loan;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryLoanRepository  implements LoanRepository
{
    private final Map<UUID, Loan> loans = new HashMap<>();

    @Override
    public void save(Loan loan)
    {
        Objects.requireNonNull(loan, "Loan cannot be null.");
        loans.put(loan.getId(), loan);
    }

    @Override
    public Optional<Loan> findById(UUID id)
    {
        Objects.requireNonNull(id, "Loan ID can't be null.");
        return Optional.ofNullable(loans.get(id));
    }

    @Override
    public List<Loan> findAll()
    {
        return List.copyOf(loans.values());
    }

    @Override
    public List<Loan> findByMemberId(UUID memberId)
    {
        Objects.requireNonNull(memberId, "Member ID can't be null.");

        return loans.values().stream()
                .filter(c -> c.getMember().getId().equals(memberId))
                .toList();
    }

    @Override
    public List<Loan> findByDueDate(LocalDate dueDate)
    {
        Objects.requireNonNull(dueDate, "Due date can't be null.");
        return loans.values().stream()
                .filter(c -> c.getDueDate().equals(dueDate))
                .toList();
    }

    @Override
    public Optional<Loan> findActiveByBookCopyId(UUID bookCopyId)
    {
        Objects.requireNonNull(bookCopyId, "Book copy ID can't be null.");

        return loans.values().stream()
                .filter(c -> c.getBookCopy().getId().equals(bookCopyId)
                && c.getStatus() == LoanStatus.ACTIVE)
                .findFirst();
    }

    @Override
    public List<Loan> findByStatus(LoanStatus status)
    {
        Objects.requireNonNull(status, "Loan status cannot be null.");

        return loans.values().stream()
                .filter(loan -> loan.getStatus() == status)
                .toList();
    }

    @Override
    public List<Loan> findOverdueLoans(LocalDate referenceDate)
    {
        Objects.requireNonNull(referenceDate, "Reference date cannot be null.");

        return loans.values()
                .stream()
                .filter(loan -> loan.getStatus() == LoanStatus.ACTIVE)
                .filter(loan -> loan.getDueDate().isBefore(referenceDate))
                .toList();
    }


}
