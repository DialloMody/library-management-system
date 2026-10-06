package com.mody.library.persistence.entity;

import com.mody.library.enums.LoanStatus;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "loans")
public class LoanEntity
{
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "member_id", nullable = false)
    private MemberEntity member;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_copy_id", nullable = false)
    private BookCopyEntity bookCopy;

    private LocalDate borrowedAt;

    private LocalDate dueDate;

    private LocalDate returnedAt;

    @Enumerated(EnumType.STRING)
    private LoanStatus status;

    public LoanEntity() { }

    public LoanEntity(UUID id, MemberEntity member, BookCopyEntity bookCopy,
                      LocalDate borrowedAt, LocalDate dueDate, LocalDate returnedAt,
                      LoanStatus status)
    {
        this.id = id;
        this.member = member;
        this.bookCopy = bookCopy;
        this.borrowedAt = borrowedAt;
        this.dueDate = dueDate;
        this.returnedAt = returnedAt;
        this.status = status;
    }

    public UUID getId()
    {
        return id;
    }

    public MemberEntity getMember()
    {
        return member;
    }

    public BookCopyEntity getBookCopy()
    {
        return bookCopy;
    }

    public LocalDate getBorrowedAt()
    {
        return borrowedAt;
    }

    public LocalDate getDueDate()
    {
        return dueDate;
    }

    public LocalDate getReturnedAt()
    {
        return returnedAt;
    }

    public LoanStatus getStatus()
    {
        return status;
    }
}
