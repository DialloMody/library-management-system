package com.mody.library.persistence.repositoryadapter;

import com.mody.library.enums.LoanStatus;
import com.mody.library.model.Loan;
import com.mody.library.persistence.objectmapper.LoanMapper;
import com.mody.library.persistence.repository.LoanJpaRepository;
import com.mody.library.repository.LoanRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaLoanRepositoryAdapter implements LoanRepository
{
    private final LoanJpaRepository loanJpaRepository;
    private final LoanMapper loanMapper;

    public JpaLoanRepositoryAdapter(LoanJpaRepository loanJpaRepository, LoanMapper loanMapper)
    {
        this.loanJpaRepository = loanJpaRepository;
        this.loanMapper = loanMapper;
    }

    @Override
    public void save(Loan loan)
    {
        Objects.requireNonNull(loan, "loan cannot be null.");
        loanJpaRepository.save(loanMapper.toEntity(loan));
    }

    @Override
    public Optional<Loan> findById(UUID id)
    {
        Objects.requireNonNull(id, "id cannot be null.");
        return loanJpaRepository.findById(id).map(loanMapper::toDomain);
    }

    @Override
    public List<Loan> findAll()
    {
        return loanJpaRepository.findAll().stream().map(loanMapper::toDomain).toList();
    }

    @Override
    public List<Loan> findByMemberId(UUID memberId)
    {
        Objects.requireNonNull(memberId, "memberId cannot be null.");

        return loanJpaRepository.findByMember_Id(memberId).stream().map(loanMapper::toDomain).toList();
    }

    @Override
    public List<Loan> findByDueDate(LocalDate dueDate)
    {
        Objects.requireNonNull(dueDate, "dueDate cannot be null.");

        return loanJpaRepository.findByDueDate(dueDate).stream().map(loanMapper::toDomain).toList();
    }

    @Override
    public Optional<Loan> findActiveByBookCopyId(UUID bookCopyId)
    {
        Objects.requireNonNull(bookCopyId, "bookCopyId cannot be null.");

        return loanJpaRepository.findByBookCopy_IdAndStatus(bookCopyId, LoanStatus.ACTIVE)
                .map(loanMapper::toDomain);
    }

    @Override
    public List<Loan> findByStatus(LoanStatus status)
    {
        Objects.requireNonNull(status, "Loan status cannot be null.");

        return loanJpaRepository.findByStatus(status)
                .stream()
                .map(loanMapper::toDomain)
                .toList();
    }

    @Override
    public List<Loan> findOverdueLoans(LocalDate referenceDate)
    {
        Objects.requireNonNull(referenceDate, "Reference date cannot be null.");

        return loanJpaRepository.findByStatusAndDueDateBefore(LoanStatus.ACTIVE, referenceDate)
                .stream()
                .map(loanMapper::toDomain)
                .toList();
    }
}
