package com.mody.library.jpaTest;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.enums.LoanStatus;
import com.mody.library.enums.MemberType;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.model.Loan;
import com.mody.library.model.Member;
import com.mody.library.persistence.entity.BookEntity;
import com.mody.library.persistence.objectmapper.BookCopyMapper;
import com.mody.library.persistence.objectmapper.BookMapper;
import com.mody.library.persistence.objectmapper.LoanMapper;
import com.mody.library.persistence.objectmapper.MemberMapper;
import com.mody.library.persistence.repository.BookCopyJpaRepository;
import com.mody.library.persistence.repository.BookJpaRepository;
import com.mody.library.persistence.repository.LoanJpaRepository;
import com.mody.library.persistence.repository.MemberJpaRepository;
import com.mody.library.persistence.repositoryadapter.JpaBookCopyRepositoryAdapter;
import com.mody.library.persistence.repositoryadapter.JpaBookRepositoryAdapter;
import com.mody.library.persistence.repositoryadapter.JpaLoanRepositoryAdapter;
import com.mody.library.persistence.repositoryadapter.JpaMemberRepositoryAdapter;
import com.mody.library.repository.BookCopyRepository;
import com.mody.library.repository.BookRepository;
import com.mody.library.repository.LoanRepository;
import com.mody.library.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cglib.core.Local;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class JpaLoanRepositoryAdapterTest
{
    private LoanRepository loanRepository;

    @Autowired
    private LoanJpaRepository loanJpaRepository;

    @Autowired
    private LoanMapper loanMapper;

    private BookCopyRepository bookCopyRepository;

    @Autowired
    private BookCopyJpaRepository bookCopyJpaRepository;

    @Autowired
    private BookCopyMapper bookCopyMapper;

    private BookRepository bookRepository;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private BookJpaRepository bookJpaRepository;

    private MemberRepository memberRepository;

    @Autowired
    private MemberJpaRepository memberJpaRepository;

    @Autowired
    private MemberMapper memberMapper;

    private Clock clock;

    @BeforeEach
    void setUp()
    {

        bookRepository = new JpaBookRepositoryAdapter(bookJpaRepository, bookMapper);

        bookCopyRepository = new JpaBookCopyRepositoryAdapter(bookCopyJpaRepository, bookCopyMapper);

        memberRepository = new JpaMemberRepositoryAdapter(memberJpaRepository, memberMapper);

        loanRepository = new JpaLoanRepositoryAdapter(loanJpaRepository, loanMapper);

        loanJpaRepository.deleteAll();
        loanJpaRepository.flush();

        bookCopyJpaRepository.deleteAll();
        bookCopyJpaRepository.flush();

        memberJpaRepository.deleteAll();
        memberJpaRepository.flush();

        bookJpaRepository.deleteAll();
        bookJpaRepository.flush();

        clock = Clock.fixed(
                Instant.parse("2026-08-28T10:00:00Z"),
                ZoneOffset.UTC
        );

    }

    @Test
    void shouldSaveAndFindLoan()
    {
        Loan loan = createLoan();

        loanRepository.save(loan);

        Optional<Loan> result = loanRepository.findById(loan.getId());

        assertTrue(result.isPresent());

        Loan loadedLoan = result.get();

        assertEquals(loan.getId(), loadedLoan.getId());
        assertEquals(loan.getMember().getId(), loadedLoan.getMember().getId());
        assertEquals(loan.getBookCopy().getId(), loadedLoan.getBookCopy().getId());
        assertEquals(loan.getBorrowedAt(), loadedLoan.getBorrowedAt());
        assertEquals(loan.getDueDate(), loadedLoan.getDueDate());
        assertEquals(loan.getStatus(), loadedLoan.getStatus());
    }

    @Test
    void shouldSaveAndFindAllLoans()
    {
        Loan loan1 = createLoan();

        BookCopy bookCopy2 = new BookCopy(
                loan1.getBookCopy().getBook()
        );

        bookCopyRepository.save(bookCopy2);

        Member member2 = new Member(
                    "Jane Smith",
                "jane@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member2);

        Loan loan2 = new Loan(
                member2,
                bookCopy2,
                LocalDate.now(clock),
                LocalDate.now(clock).plusDays(14),
                clock
        );

        loanRepository.save(loan1);
        loanRepository.save(loan2);

        List<Loan> result = loanRepository.findAll();

        assertEquals(2, result.size());
    }

    @Test
    void shouldFindByMemberId()
    {
        Loan loan = createLoan();

        loanRepository.save(loan);

        List<Loan> result = loanRepository.findByMemberId(loan.getMember().getId());

        assertEquals(1, result.size());
        assertEquals(loan.getId(), result.getFirst().getId());
        assertEquals(loan.getMember().getId(), result.getFirst().getMember().getId());
    }

    @Test
    void shouldFindByDueDate()
    {
        Loan loan = createLoan();
        loanRepository.save(loan);

        List<Loan> result = loanRepository.findByDueDate(loan.getDueDate());

        assertEquals(1, result.size());
        assertEquals(loan.getId(), result.getFirst().getId());
        assertEquals(loan.getDueDate(), result.getFirst().getDueDate());
    }

    @Test
    void shouldFindActiveLoansByBookCopyId()
    {
        Loan loan = createLoan();
        loanRepository.save(loan);

        Optional<Loan> result = loanRepository.findActiveByBookCopyId(loan.getBookCopy().getId());

        assertTrue(result.isPresent());
        assertEquals(loan.getId(), result.get().getId());
        assertEquals(LoanStatus.ACTIVE, result.get().getStatus());
    }

    @Test
    void shouldNotFindReturnedLoanByBookCopyId()
    {
        Loan loan = createLoan();

        loan.returnLoan();
        loanRepository.save(loan);

        Optional<Loan> result = loanRepository.findActiveByBookCopyId(loan.getBookCopy().getId());

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindLoansByStatus()
    {
        List<Loan> loans = createLoansWithDifferentStatuses();
        Loan activeLoan = loans.getFirst();

        List<Loan> result =
                loanRepository.findByStatus(LoanStatus.ACTIVE);

        assertEquals(1, result.size());
        assertEquals(activeLoan.getId(), result.getFirst().getId());
        assertEquals(LoanStatus.ACTIVE, result.getFirst().getStatus());
    }

    @Test
    void shouldFindReturnedLoansByStatus()
    {
        List<Loan> loans = createLoansWithDifferentStatuses();
        Loan returnedLoan = loans.get(1);

        List<Loan> result =
                loanRepository.findByStatus(LoanStatus.RETURNED);

        assertEquals(1, result.size());
        assertEquals(returnedLoan.getId(), result.getFirst().getId());
        assertEquals(LoanStatus.RETURNED, result.getFirst().getStatus());
    }

    @Test
    void shouldFindOverdueLoans()
    {
        LocalDate today = LocalDate.now(clock);

        Loan overdueLoan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        loanRepository.save(overdueLoan);

        List<Loan> result = loanRepository.findOverdueLoans(today);

        assertEquals(1, result.size());
        assertEquals(overdueLoan.getId(), result.getFirst().getId());
        assertEquals(LoanStatus.ACTIVE, result.getFirst().getStatus());
        assertEquals(overdueLoan.getDueDate(), result.getFirst().getDueDate());
    }

    @Test
    void shouldExcludeLoansWithFutureDueDates()
    {
        LocalDate today = LocalDate.now(clock);

        Loan overdueLoan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        Loan nonOverdueLoan = createAdditonalLoan(
                overdueLoan,
                today.minusDays(7),
                today.plusDays(7)
        );

        loanRepository.save(overdueLoan);
        loanRepository.save(nonOverdueLoan);

        List<Loan> result = loanRepository.findOverdueLoans(today);

        assertEquals(1, result.size());
        assertEquals(overdueLoan.getId(), result.get(0).getId());
    }

    @Test
    void shouldExcludeReturnedLoansWhenFindingOverdueLoans()
    {
        LocalDate today = LocalDate.now(clock);

        Loan overdueLoan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        Loan returnedLoan = createAdditonalLoan(
                overdueLoan,
                overdueLoan.getBorrowedAt(),
                overdueLoan.getDueDate()
        );

        returnedLoan.returnLoan();

        loanRepository.save(overdueLoan);
        loanRepository.save(returnedLoan);

        List<Loan> result = loanRepository.findOverdueLoans(today);

        assertEquals(1, result.size());
        assertEquals(overdueLoan.getId(), result.get(0).getId());
        assertEquals(LoanStatus.ACTIVE, result.get(0).getStatus());
    }

    private Loan createLoan()
    {
        LocalDate borrowedAt = LocalDate.now(clock);

        return createLoan(
                borrowedAt,
                borrowedAt.plusDays(14)
        );
    }

    private Loan createLoan(LocalDate borrowedAt, LocalDate dueDate)
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        bookRepository.save(book);

        BookCopy bookCopy = new BookCopy(book);
        bookCopyRepository.save(bookCopy);

        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member);

        return new Loan(
                member,
                bookCopy,
                borrowedAt,
                dueDate,
                clock
        );
    }

    private Loan createAdditonalLoan(
            Loan existingLoan,
            LocalDate borrowedAt,
            LocalDate dueDate
    )
    {
        BookCopy bookCopy = new BookCopy(
                existingLoan.getBookCopy().getBook()
        );

        bookCopyRepository.save(bookCopy);

        return new Loan(
                existingLoan.getMember(),
                bookCopy,
                borrowedAt,
                dueDate,
                clock
        );
    }

    private List<Loan> createLoansWithDifferentStatuses()
    {
        Loan activeLoan = createLoan();

        Loan returnedLoan = createAdditonalLoan(
                activeLoan,
                activeLoan.getBorrowedAt(),
                activeLoan.getDueDate()
        );

        returnedLoan.returnLoan();

        loanRepository.save(activeLoan);
        loanRepository.save(returnedLoan);

        return List.of(activeLoan, returnedLoan);
    }

    @Test
    void shouldExcludeLoansDueOnReferenceDate()
    {
        LocalDate today = LocalDate.now(clock);

        Loan overdueLoan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        Loan loanDueToday = createAdditonalLoan(
                overdueLoan,
                today.minusDays(14),
                today
        );

        loanRepository.save(overdueLoan);
        loanRepository.save(loanDueToday);

        List<Loan> result = loanRepository.findOverdueLoans(today);

        assertEquals(1, result.size());
        assertEquals(overdueLoan.getId(), result.getFirst().getId());
    }

    @Test
    void shouldFindMultipleOverdueLoans()
    {
        LocalDate today = LocalDate.now(clock);

        Loan overdueLoan1 = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        Loan overdueLoan2 = createAdditonalLoan(
                overdueLoan1,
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
        assertEquals(1, result.size());
        assertEquals(loan.getId(), result.getFirst().getId());
    }
}
