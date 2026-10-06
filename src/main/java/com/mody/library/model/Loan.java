package com.mody.library.model;

import com.mody.library.enums.LoanStatus;
import com.mody.library.enums.MemberType;
import org.springframework.cglib.core.Local;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class Loan
{
    private final UUID id;
    private final Member member;
    private final BookCopy bookCopy;
    private final LocalDate borrowedAt;
    private final LocalDate dueDate;

    private LocalDate returnedAt;
    private LoanStatus status;

    private final Clock clock;

    public Loan(Member member, BookCopy bookCopy, LocalDate borrowedAt, LocalDate dueDate, Clock clock)
    {
        this.id = UUID.randomUUID();
        this.member = Objects.requireNonNull(member,"Member cannot be null.");
        this.bookCopy = Objects.requireNonNull(bookCopy,"Book copy cannot be null.");
        this.borrowedAt = Objects.requireNonNull(borrowedAt,"Borrowed date cannot be null.");
        this.dueDate = Objects.requireNonNull(dueDate,"Due date cannot be null.");
        this.clock = Objects.requireNonNull(clock,"Clock cannot be null.");

        if (! dueDate.isAfter(borrowedAt) )
        {
            throw new IllegalArgumentException("Due date must be after borrowed date.");
        }

        this.status = LoanStatus.ACTIVE;
        this.returnedAt = null;
    }

    private Loan(
            UUID id,
            Member member,
            BookCopy bookCopy,
            LocalDate borrowedAt,
            LocalDate dueDate,
            LocalDate returnedAt,
            LoanStatus status,
            Clock clock)
    {
        this.id = Objects.requireNonNull(id, "Loan id cannot be null.");
        this.member = Objects.requireNonNull(member, "Member cannot be null.");
        this.bookCopy = Objects.requireNonNull(bookCopy, "Book copy cannot be null.");
        this.borrowedAt = Objects.requireNonNull(borrowedAt, "Borrowed date cannot be null.");
        this.dueDate = Objects.requireNonNull(dueDate, "Due date cannot be null.");
        this.status = Objects.requireNonNull(status, "Loan status cannot be null.");
        this.clock = Objects.requireNonNull(clock, "Clock cannot be null.");

        if (!dueDate.isAfter(borrowedAt))
        {
            throw new IllegalArgumentException("Due date must be after borrowed date.");
        }

        this.returnedAt = returnedAt;
    }

    public void returnLoan()
    {
        if (status != LoanStatus.ACTIVE)
        {
            throw new IllegalStateException("Loan has already been returned.");
        }
        returnedAt = LocalDate.now(clock);
        status = LoanStatus.RETURNED;
    }

    public boolean isOverdue()
    {
        return status == LoanStatus.ACTIVE && LocalDate.now(clock).isAfter(dueDate);
    }

    @Override
    public boolean equals(Object o)
    {
        if (!(o instanceof Loan loan)) return false;
        return Objects.equals(id, loan.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public UUID getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public BookCopy getBookCopy() {
        return bookCopy;
    }

    public LocalDate getBorrowedAt() {
        return borrowedAt;
    }

    public LocalDate getDueDate() {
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

    public Clock getClock() {
        return clock;
    }

    public static Loan reconstruct(
            UUID id,
            Member member,
            BookCopy bookCopy,
            LocalDate borrowedAt,
            LocalDate dueDate,
            LocalDate returnedAt,
            LoanStatus status,
            Clock clock
    )
    {
        return new Loan(id, member, bookCopy, borrowedAt, dueDate, returnedAt, status, clock);
    }
}
