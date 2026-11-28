package com.mody.library.repository;

import com.mody.library.enums.LoanStatus;
import com.mody.library.enums.MemberType;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.model.Loan;
import com.mody.library.model.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cglib.core.Local;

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
    private InMemoryLoanRepository loanRepository;
    private Clock clock;

    @BeforeEach
    void setUp()
    {
        loanRepository = new InMemoryLoanRepository();
        clock = Clock.fixed(
                Instant.parse("2026-08-28T10:00:00Z"),
                ZoneOffset.UTC
        );
    }

    @Test
    void shouldSaveLoan()
    {
        Loan loan = createLoan();

        loanRepository.save(loan);

        List<Loan> result = loanRepository.findAll();

        assertEquals(List.of(loan), result);
    }

    @Test
    void shouldFindLoanByLoanId()
    {
        Loan loan = createLoan();

        loanRepository.save(loan);
        Optional<Loan> result = loanRepository.findById(loan.getId());

        assertEquals(Optional.of(loan), result);
        assertTrue(result.isPresent());
    }

    @Test
    void shouldReturnEmptyWhenLoanDoesNotExist()
    {
        Optional<Loan> result = loanRepository.findById(UUID.randomUUID());
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindLoanByMemberId()
    {
        Loan loan = createLoan();

        loanRepository.save(loan);
        List<Loan> result = loanRepository.findByMemberId(loan.getMember().getId());

        assertEquals(1, result.size());
        assertTrue(result.contains(loan));
    }

    @Test
    void shouldReturnEmptyListWhenNoLoanMatchesMemberId()
    {
        loanRepository.save(createLoan());
        List<Loan> result = loanRepository.findByMemberId(UUID.randomUUID());
        assertTrue(result.isEmpty());
    }

    @Test
    void  shouldFindLoanByBookCopyId()
    {
        Loan loan = createLoan();

        loanRepository.save(loan);
        Optional<Loan> result = loanRepository.findActiveByBookCopyId(loan.getBookCopy().getId());

        assertTrue(result.isPresent());
        assertEquals(loan, result.get());

    }

    @Test
    void shouldFindAllLoans()
    {
        Loan loan1 = createLoan();
        Loan loan2 = createLoan();

        saveLoans(loan1, loan2);

        List<Loan> result = loanRepository.findAll();

        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(loan1, loan2)));
    }

    @Test
    void shouldFindByDueDate()
    {
        Loan loan1 = createLoan(
                LocalDate.of(2026,9,1),
                LocalDate.of(2026,10,1)
        );

        Loan loan2 = createLoan(
                LocalDate.of(2026,8,22),
                LocalDate.of(2026,9,22)
        );

        saveLoans(loan1, loan2);

        List<Loan> result =
                loanRepository.findByDueDate(LocalDate.of(2026,9,22));

        assertEquals(List.of(loan2), result);
    }

    @Test
    void shouldNotFindReturnedLoanByBookCopyId()
    {
        Loan loan = createLoan();
        loanRepository.save(loan);

        loan.returnLoan();

        Optional<Loan>  result = loanRepository.findActiveByBookCopyId(loan.getBookCopy().getId());

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenNoLoanMatchesDueDate()
    {
        loanRepository.save(createLoan());

        List<Loan> result = loanRepository.findByDueDate(LocalDate.of(2030,1,1));

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectNullLoanWhenSavingLoan()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> loanRepository.save(null));
        assertEquals("Loan cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullLoanIdWhenFindingById()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> loanRepository.findById(null));
        assertEquals("Loan ID can't be null.", e.getMessage());
    }

    @Test
    void shouldReturnUnmodifiableLoanListFromFindAll()
    {
        Loan loan = createLoan();
        loanRepository.save(loan);
        List<Loan> result = loanRepository.findAll();

        assertThrows(UnsupportedOperationException.class, result::clear);
    }

    @Test
    void shouldRejectNullMemberIdWhenFindingByMemberId()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> loanRepository.findByMemberId(null));
        assertEquals("Member ID can't be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullDueDateWhenFindingByDueDate()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> loanRepository.findByDueDate(null));
        assertEquals("Due date can't be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullBookCopyIdWhenFindingActiveLoan()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> loanRepository.findActiveByBookCopyId(null));
        assertEquals("Book copy ID can't be null.", e.getMessage());
    }

    @Test
    void shouldFindLoansByStatus()
    {
        Loan activeLoan = createLoan();
        Loan returnedLoan = createLoan();

        returnedLoan.returnLoan();

        saveLoans(activeLoan, returnedLoan);

        List<Loan> result =
                loanRepository.findByStatus(LoanStatus.ACTIVE);

        assertEquals(List.of(activeLoan), result);
    }

    @Test
    void shouldReturnEmptyListWhenNoLoansMatchStatus()
    {
        Loan activeLoan = createLoan();
        loanRepository.save(activeLoan);

        List<Loan> result = loanRepository.findByStatus(LoanStatus.RETURNED);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectNullStatusWhenFindingLoansByStatus()
    {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> loanRepository.findByStatus(null));

        assertEquals("Loan status cannot be null.", exception.getMessage());
    }

    @Test
    void shouldFindOverdueLoans()
    {
        LocalDate today = LocalDate.now(clock);

        Loan overdueLoan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        Loan nonOverdueLoan = createLoan(
                today.minusDays(7),
                today.plusDays(7)
        );

        loanRepository.save(overdueLoan);
        loanRepository.save(nonOverdueLoan);

        List<Loan> result = loanRepository.findOverdueLoans(today);

        assertEquals(List.of(overdueLoan), result);
    }

    @Test
    void shouldExcludeReturnedLoansWhenFindingOverdueLoans()
    {
        LocalDate today = LocalDate.now(clock);

        Loan overdueLoan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        Loan returnedLoan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        returnedLoan.returnLoan();

        loanRepository.save(overdueLoan);
        loanRepository.save(returnedLoan);

        List<Loan> result = loanRepository.findOverdueLoans(today);

        assertEquals(List.of(overdueLoan), result);
    }

    @Test
    void shouldExcludeLoansDueOnReferenceDate()
    {
        LocalDate today = LocalDate.now(clock);

        Loan overdueLoan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        Loan loanDueToday = createLoan(
                today.minusDays(14),
                today
        );

        loanRepository.save(overdueLoan);
        loanRepository.save(loanDueToday);

        List<Loan> result = loanRepository.findOverdueLoans(today);

        assertEquals(List.of(overdueLoan), result);
    }

    @Test
    void shouldFindMultipleOverdueLoans()
    {
        LocalDate today = LocalDate.now(clock);

        Loan overdueLoan1 = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        Loan overdueLoan2 = createLoan(
                today.minusDays(20),
                today.minusDays(5)
        );

        loanRepository.save(overdueLoan1);
        loanRepository.save(overdueLoan2);

        List<Loan> result = loanRepository.findOverdueLoans(today);

        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(overdueLoan1, overdueLoan2)));
    }

    @Test
    void shouldReturnEmptyListWhenNoLoansAreOverdue()
    {
        LocalDate today = LocalDate.now(clock);

        Loan nonOverdueLoan = createLoan(
                today.minusDays(7),
                today.plusDays(7)
        );

        loanRepository.save(nonOverdueLoan);

        List<Loan> result = loanRepository.findOverdueLoans(today);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectNullReferenceDateWhenFindingOverdueLoans()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> loanRepository.findOverdueLoans(null)
        );

        assertEquals("Reference date cannot be null.", exception.getMessage());
    }

    @Test
    void shouldUseProvidedReferenceDateWhenFindingOverdueLoans()
    {
        LocalDate today = LocalDate.now(clock);
        LocalDate referenceDate = today.plusDays(10);

        Loan loan = createLoan(
                today.minusDays(7),
                today.plusDays(7)
        );

        loanRepository.save(loan);

        List<Loan> result = loanRepository.findOverdueLoans(referenceDate);

        assertFalse(loan.isOverdue());
        assertEquals(List.of(loan), result);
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

    private Loan createLoan()
    {
        return createLoan(
                LocalDate.of(2026,9,1),
                LocalDate.of(2026,10,1)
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

    private void saveLoans(Loan... loans)
    {
        for (Loan loan : loans)
        {
            loanRepository.save(loan);
        }
    }


}
