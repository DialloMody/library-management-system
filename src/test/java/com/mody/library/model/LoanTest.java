package com.mody.library.model;

import com.mody.library.enums.LoanStatus;
import com.mody.library.enums.MemberType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cglib.core.Local;

import java.time.*;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class LoanTest
{
    private Clock clock;

    @BeforeEach()
    void setUp()
    {
        clock = Clock.fixed(
                Instant.parse("2026-08-28T10:00:00Z"),
                ZoneOffset.UTC
        );
    }

    @Test
    void shouldCreateLoan()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy bookCopy = new BookCopy(book);

        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Loan loan = new Loan(
                member,
                bookCopy,
                LocalDate.of(2026,8,24),
                LocalDate.of(2026,9,7),
                clock
        );


        assertNotNull(loan.getId());
        assertEquals(member, loan.getMember());
        assertEquals(bookCopy, loan.getBookCopy());
        assertEquals(LocalDate.of(2026,8,24), loan.getBorrowedAt());
        assertEquals(LocalDate.of(2026,9,7), loan.getDueDate());
        assertEquals(LoanStatus.ACTIVE, loan.getStatus());
        assertNull(loan.getReturnedAt());
    }

    @Test
    void shouldReturnActiveLoan()
    {
        Loan loan = createLoan();

        loan.returnLoan();

        assertEquals(LoanStatus.RETURNED, loan.getStatus());
        assertNotNull(loan.getReturnedAt());
    }

    @Test
    void shouldRejectDueDateBeforeBorrowedDate()
    {
        LocalDate borrowedAt = LocalDate.now(clock);
        LocalDate dueDate = borrowedAt.minusDays(1);

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> createLoan(borrowedAt, dueDate)
        );

        assertEquals("Due date must be after borrowed date.", e.getMessage());

    }

    @Test
    void shouldRejectDueDateEqualToBorrowedDate()
    {
        LocalDate today = LocalDate.now(clock);

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> createLoan(today, today)
        );

        assertEquals("Due date must be after borrowed date.", e.getMessage());
    }

    @Test
    void shouldNotReturnAlreadyReturnedLoan()
    {
        Loan loan = createLoan();

        loan.returnLoan();

        IllegalStateException e = assertThrows(IllegalStateException.class, loan::returnLoan);

        assertEquals("Loan has already been returned.", e.getMessage());
    }

    @Test
    void shouldNotConsiderDifferentLoansEqual()
    {
        Loan loan1 = createLoan();
        Loan loan2 = createLoan();

        assertNotEquals(loan1, loan2);
    }

    @Test
    void shouldConsiderLoanEqualToItself()
    {
        Loan loan = createLoan();

        assertEquals(loan, loan);
    }

    @Test
    void shouldNotConsiderLoanEqualToNull()
    {
        Loan loan = createLoan();
        assertNotEquals(null, loan);
    }

    @Test
    void shouldNotBeOverdueOnDueDate()
    {
        LocalDate today = LocalDate.now(clock);


        Loan loan = createLoan(
                today.minusDays(8),
                today
        );

        assertFalse(loan.isOverdue());
    }

    @Test
    void shouldRejectNullClock()
    {
        NullPointerException e =  assertThrows(NullPointerException.class,()-> new Loan(
                createMember(), createBookCopy(),LocalDate.of(2026,8,20),
                LocalDate.of(2026,8,27),
                null
        ));
        assertEquals("Clock cannot be null.", e.getMessage());

    }

    @Test
    void shouldNotBeOverdueWhenLoanHasBeenReturned()
    {
        LocalDate today = LocalDate.now(clock);

        Loan loan = createLoan(
                today.minusDays(18),
                today.minusDays(8)
        );

        loan.returnLoan();

        assertFalse(loan.isOverdue());
    }

    @Test
    void shouldBeOverdueWhenActiveLoanIsPastDueDate()
    {
        LocalDate today = LocalDate.now(clock);

        Loan loan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        assertTrue(loan.isOverdue());
    }

    @Test
    void shouldNotBeOverdueWhenDueDateIsInTheFuture()
    {
        LocalDate today = LocalDate.now(clock);

        Loan loan = createLoan(
                today.minusDays(7),
                today.plusDays(7)
        );

        assertFalse(loan.isOverdue());
    }

    private Member createMember()
    {
        return Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );
    }

    private BookCopy createBookCopy()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        return new BookCopy( book );
    }

    private Loan createLoan()
    {
        return createLoan(
                LocalDate.of(2026,8,24),
                LocalDate.of(2026,9,7)
        );
    }

    private Loan createLoan(LocalDate borrowedAt, LocalDate dueDate)
    {
        return new Loan(
                createMember(),
                createBookCopy(),
                borrowedAt,
                dueDate,
                clock
        );
    }
}
