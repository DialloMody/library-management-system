package com.mody.library.persistence.repository;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.enums.LoanStatus;
import com.mody.library.model.Loan;
import com.mody.library.persistence.entity.BookCopyEntity;
import com.mody.library.persistence.entity.LoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoanJpaRepository extends JpaRepository<LoanEntity, UUID>
{
    List<LoanEntity> findByMember_Id(UUID memberId);

    List<LoanEntity> findByDueDate(LocalDate dueDate);

    Optional<LoanEntity> findByBookCopy_IdAndStatus(
            UUID bookCopyId,
            LoanStatus status);

    List<LoanEntity> findByStatus(LoanStatus status);

    List<LoanEntity> findByStatusAndDueDateBefore(
            LoanStatus status,
            LocalDate referenceDate);

}
