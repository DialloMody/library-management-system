package com.mody.library.repository;

import com.mody.library.enums.MemberType;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.model.Loan;
import com.mody.library.model.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryLoanRepositoryTest
{
    private InMemoryLoanRepository repository;
    private Clock clock;

    @BeforeEach
    void setUp()
    {
        repository = new InMemoryLoanRepository();
        clock = Clock.fixed(
                Instant.parse("2026-08-28T10:00:00Z"),
                ZoneOffset.UTC
        );
    }

    @Test
    void shouldSaveLoan()
    {
        Loan loan = new Loan(
                createMember(),
                createBookCopy(),
                LocalDate.of(2026,9,1),
                LocalDate.of(2026,10,1),
                clock);

        repository.save(loan);
        List<Loan> loans = repository.findAll();

        assertEquals(1, loans.size());
        assertTrue(loans.contains(loan));
    }

    @Test
    void shouldFindLoanByLoanId()
    {
        Loan loan = createLoan();

        repository.save(loan);
        Optional<Loan> resultat = repository.findById(loan.getId());

        assertTrue(resultat.isPresent());
    }

    @Test
    void shouldReturnEmptyWhenLoanDoesNotExist()
    {
        Optional<Loan> result = repository.findById(UUID.randomUUID());
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindLoanByMemberId()
    {
        Loan loan = createLoan();

        repository.save(loan);
        List<Loan> result = repository.findByMemberId(loan.getMember().getId());

        assertEquals(1, result.size());
        assertTrue(result.contains(loan));
    }

    @Test
    void shouldReturnEmptyListWhenNoLoanMatchesMemberId()
    {
        repository.save(createLoan());
        List<Loan> result = repository.findByMemberId(UUID.randomUUID());
        assertTrue(result.isEmpty());
    }

    @Test
    void  shouldFindLoanByBookCopyId()
    {
        Loan loan = createLoan();

        repository.save(loan);
        Optional<Loan> result = repository.findActiveByBookCopyId(loan.getBookCopy().getId());

        assertTrue(result.isPresent());
        assertEquals(loan, result.get());

    }

    @Test
    void shouldFindAllLoans()
    {
        Loan loan1 = createLoan();
        Loan loan2 = createLoan();

        repository.save(loan1);
        repository.save(loan2);
        List<Loan> result = repository.findAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(loan1));
        assertTrue(result.contains(loan2));
    }

    @Test
    void shouldFindByDueDate()
    {
        Loan loan1 = new Loan(createMember(),
                createBookCopy(),
                LocalDate.of(2026,9,1),
                LocalDate.of(2026,10,1),
                clock);

        Loan loan2 = new Loan(
                createMember(),
                createBookCopy(),
                LocalDate.of(2026,8,22),
                LocalDate.of(2026,9,22),
                clock
        );

        repository.save(loan1);
        repository.save(loan2);

        List<Loan> result = repository.findByDueDate(LocalDate.of(2026,9,22));

        assertEquals(1, result.size());
        assertTrue(result.contains(loan2));
    }

    @Test
    void shouldNotFindReturnedLoanByBookCopyId()
    {
        Loan loan = createLoan();
        repository.save(loan);

        loan.returnLoan();

        Optional<Loan>  result = repository.findActiveByBookCopyId(loan.getBookCopy().getId());

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenNoLoanMatchesDueDate()
    {
        repository.save(createLoan());

        List<Loan> result = repository.findByDueDate(LocalDate.of(2030,1,1));

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectNullLoanWhenSavingLoan()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.save(null));
        assertEquals("Loan cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullLoanIdWhenFindingById()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.findById(null));
        assertEquals("Loan ID can't be null.", e.getMessage());
    }

    @Test
    void shouldReturnUnmodifiableLoanListFromFindAll()
    {
        Loan loan = createLoan();
        repository.save(loan);
        List<Loan> result = repository.findAll();

        assertThrows(UnsupportedOperationException.class, result::clear);
    }

    @Test
    void shouldRejectNullMemberIdWhenFindingByMemberId()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.findByMemberId(null));
        assertEquals("Member ID can't be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullDueDateWhenFindingByDueDate()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.findByDueDate(null));
        assertEquals("Due date can't be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullBookCopyIdWhenFindingActiveLoan()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.findActiveByBookCopyId(null));
        assertEquals("Book copy ID can't be null.", e.getMessage());
    }


    private Book createBook()
    {
        return new Book("9780134685991","Effective Java", "Joshua Bloch", 2018);
    }

    private BookCopy createBookCopy()
    {
        Book book = createBook();
        return new BookCopy( book );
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

    private Loan  createLoan()
    {
        return new Loan(createMember(),
                createBookCopy(),
                LocalDate.of(2026,9,1),
                LocalDate.of(2026,10,1),
                clock);
    }
}
