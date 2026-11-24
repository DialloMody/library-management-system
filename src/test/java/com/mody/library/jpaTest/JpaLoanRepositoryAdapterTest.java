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
import org.springframework.test.annotation.DirtiesContext;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
//        Book book = new Book(
//                "9780134685991",
//                "Effective Java",
//                "Joshua Bloch",
//                2018
//        );
//        bookRepository.save(book);
//
//        BookCopy bookCopy1 = new BookCopy(book);
//        BookCopy bookCopy2 = new BookCopy(book);
//        bookCopyRepository.save(bookCopy1);
//        bookCopyRepository.save(bookCopy2);
//
//        Member member1 = Member.reconstitute(
//                UUID.randomUUID(),
//                "John Smith",
//                "john@example.com",
//                MemberType.STANDARD
//        );
//
//        Member member2 = Member.reconstitute(
//                UUID.randomUUID(),
//                "Jane Smith",
//                "jane@example.com",
//                MemberType.STANDARD
//        );
//
//        memberRepository.save(member1);
//        memberRepository.save(member2);
//
//        LocalDate borrowedAt = LocalDate.of(2026,8,15);
//        LocalDate duedateAt = LocalDate.of(2026,8,30);
//
//        Loan loan1 = new Loan(
//                member1, bookCopy1, borrowedAt, duedateAt, clock
//        );
//
//        LocalDate borrowedAt1 = LocalDate.of(2026,8,14);
//        LocalDate duedateAt1 = LocalDate.of(2026,8,29);
//
//        Loan loan2 = new Loan(
//                member2, bookCopy2, borrowedAt1, duedateAt1, clock
//        );
//
//        loanRepository.save(loan1);
//        loanRepository.save(loan2);
//
//        List<Loan> loans = loanRepository.findAll();
//
//        assertEquals(2, loans.size());
//
//        assertTrue(loans.contains(loan1));
//        assertTrue(loans.contains(loan2));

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
//        Book book = new Book(
//                "9780134685991",
//                "Effective Java",
//                "Joshua Bloch",
//                2018
//        );
//        bookRepository.save(book);
//
//        BookCopy bookCopy1 = new BookCopy(book);
//        BookCopy bookCopy2 = new BookCopy(book);
//
//        bookCopyRepository.save(bookCopy1);
//        bookCopyRepository.save(bookCopy2);
//
//        Member member = new Member(
//                "John Smith",
//                "john@example.com",
//                MemberType.STANDARD
//        );
//        memberRepository.save(member);
//
//        LocalDate borrowedAt = LocalDate.now(clock);
//        LocalDate dueDate = borrowedAt.plusDays(14);
//
//        Loan activeLoan = new Loan(
//                member, bookCopy1, borrowedAt, dueDate, clock
//        );
//
//        Loan returnedLoan = new Loan(
//                member, bookCopy2, borrowedAt, dueDate, clock
//        );
//
//        returnedLoan.returnLoan();
//
//        loanRepository.save(activeLoan);
//        loanRepository.save(returnedLoan);
//
//        List<Loan> result =
//                loanRepository.findByStatus(LoanStatus.RETURNED);
//
//        assertEquals(1, result.size());
//        assertEquals(returnedLoan.getId(), result.getFirst().getId());
//        assertEquals(LoanStatus.RETURNED, result.getFirst().getStatus());

        List<Loan> loans = createLoansWithDifferentStatuses();
        Loan returnedLoan = loans.get(1);

        List<Loan> result =
                loanRepository.findByStatus(LoanStatus.RETURNED);

        assertEquals(1, result.size());
        assertEquals(returnedLoan.getId(), result.getFirst().getId());
        assertEquals(LoanStatus.RETURNED, result.getFirst().getStatus());
    }

    private Loan createLoan()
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

        LocalDate borrowedAt = LocalDate.now(clock);

        return new Loan(
                member,
                bookCopy,
                borrowedAt,
                borrowedAt.plusDays(14),
                clock
        );
    }

    private List<Loan> createLoansWithDifferentStatuses()
    {
        Loan activeLoan = createLoan();

        BookCopy secondCopy = new BookCopy(activeLoan.getBookCopy().getBook());

        bookCopyRepository.save(secondCopy);

        Loan returnedLoan = new Loan(
                activeLoan.getMember(),
                secondCopy,
                activeLoan.getBorrowedAt(),
                activeLoan.getDueDate(),
                clock
        );

        returnedLoan.returnLoan();

        loanRepository.save(activeLoan);
        loanRepository.save(returnedLoan);

        return List.of(activeLoan, returnedLoan);
    }
}
