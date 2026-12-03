package com.mody.library.service;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.enums.LoanStatus;
import com.mody.library.enums.MemberType;
import com.mody.library.enums.ReservationStatus;
import com.mody.library.exception.*;
import com.mody.library.model.*;
import com.mody.library.policy.BorrowingPolicy;
import com.mody.library.policy.StandardBorrowingPolicy;
import com.mody.library.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cglib.core.Local;

import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class LibraryServiceImplTest
{
    private LibraryService libraryService;

    private  MemberRepository memberRepository;
    private  BookCopyRepository bookCopyRepository;
    private  BookRepository bookRepository;
    private  ReservationRepository reservationRepository;
    private  LoanRepository loanRepository;
    private  BorrowingPolicy borrowingPolicy;

    private Clock clock;

    @BeforeEach
    void setUp()
    {
        memberRepository = new InMemoryMemberRepository();
        bookRepository = new InMemoryBookRepository();
        bookCopyRepository = new InMemoryBookCopyRepository();
        reservationRepository = new InMemoryReservationRepository();
        loanRepository = new InMemoryLoanRepository();
        borrowingPolicy =  new StandardBorrowingPolicy();

        clock = Clock.fixed(
                Instant.parse("2026-09-08T10:00:00Z"),
                ZoneOffset.UTC
        );

        libraryService = new LibraryServiceImpl(
                memberRepository,
                bookCopyRepository,
                bookRepository,
                reservationRepository,
                loanRepository,
                borrowingPolicy,
                clock);
    }

    @Test
    void shouldBorrowBookSuccessfully()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );
        memberRepository.save(member);

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy bookCopy = new BookCopy(book);

        bookCopyRepository.save(bookCopy);

        Loan loan = libraryService.borrowBook(
                member.getId(),
                book.getIsbn());

        assertEquals(member.getId(),  loan.getMember().getId() );
        assertEquals(bookCopy.getId(),  loan.getBookCopy().getId());
        assertEquals(BookCopyStatus.BORROWED, bookCopy.getStatus());
        assertEquals(LocalDate.now(clock), loan.getBorrowedAt());
        assertEquals(
                loan.getBorrowedAt().plusDays(14),
                loan.getDueDate()
        );

        Optional<Loan> result = loanRepository.findById( loan.getId() );
        assertTrue(result.isPresent());
        assertEquals( loan, result.get() );
    }

    @Test
    void shouldThrowWhenMemberDoesNotExist()
    {
        UUID memberId = UUID.randomUUID();

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        MemberNotFoundException e = assertThrows(
                MemberNotFoundException.class,
                () -> libraryService.borrowBook(memberId, book.getIsbn())
        );

        assertEquals("Member not found.", e.getMessage());
    }

    @Test
    void shouldThrowWhenBookIsNotAvailable()
    {
        String isbn = "00000000000";

        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member);

        BookNotAvailableException e = assertThrows(
                BookNotAvailableException.class,
                () -> libraryService.borrowBook(member.getId(), isbn)
        );

        assertEquals("Book is not available.", e.getMessage());
    }

    @Test
    void shouldRejectNullMemberId()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        NullPointerException e = assertThrows(NullPointerException.class,
                () -> libraryService.borrowBook(null, book.getIsbn()));

        assertEquals("Member id cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullIsbn()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        NullPointerException e = assertThrows(NullPointerException.class,
                () ->  libraryService.borrowBook(member.getId(), null));
        assertEquals("ISBN cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectBlankIsbn()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> libraryService.borrowBook(member.getId(), "   ")
        );

        assertEquals("ISBN cannot be blank.", e.getMessage());
    }

    @Test
    void shouldReturnBookSuccessfully()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy bookCopy = new BookCopy(book);
        bookCopy.borrow();

        LocalDate borrowedAt = LocalDate.now(clock);
        LocalDate dueDate = borrowedAt.plusDays(14);

        Loan loan = new Loan(
                member,
                bookCopy,
                borrowedAt,
                dueDate,
                clock
        );

        loanRepository.save(loan);

        libraryService.returnBook(loan.getId());

        assertEquals(BookCopyStatus.AVAILABLE, bookCopy.getStatus());
        assertEquals(LoanStatus.RETURNED, loan.getStatus());
        assertEquals(LocalDate.now(clock), loan.getReturnedAt());

        Optional<Loan> result = loanRepository.findById(loan.getId());

        assertTrue(result.isPresent());
        assertEquals(loan, result.get());
    }

    @Test
    void shouldThrowWhenLoanDoesNotExist()
    {
        UUID loanId = UUID.randomUUID();

        LoanNotFoundException e = assertThrows(
                LoanNotFoundException.class,
                () -> libraryService.returnBook(loanId));

        assertEquals("Loan id not found.", e.getMessage());
    }

    @Test
    void shouldRejectNullLoanId()
    {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> libraryService.returnBook(null));
        assertEquals("Loan id cannot be null.", e.getMessage());
    }

    @Test
    void shouldThrowWhenLoanIsAlreadyReturned()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy bookCopy = new BookCopy(book);
        bookCopy.borrow();

        LocalDate borrowedAt = LocalDate.now(clock);
        LocalDate dueDate = borrowedAt.plusDays(14);

        Loan loan = new Loan(
                member,
                bookCopy,
                borrowedAt,
                dueDate,
                clock
        );
        loanRepository.save(loan);

        libraryService.returnBook(loan.getId());

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> libraryService.returnBook(loan.getId()));
        assertEquals("Loan has already been returned.", e.getMessage());

    }

    @Test
    void shouldReserveBookSuccessfully()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        memberRepository.save(member);
        bookRepository.save(book);

        Reservation reservation = libraryService.reserveBook(member.getId(), book.getIsbn());

        assertEquals(member.getId(), reservation.getMember().getId());
        assertEquals(book.getIsbn(), reservation.getBook().getIsbn());
        assertEquals(LocalDate.now(clock), reservation.getReservedAt());
        assertEquals(ReservationStatus.ACTIVE, reservation.getStatus());

        Optional<Reservation> result = reservationRepository.findById(reservation.getId());

        assertTrue(result.isPresent());
        assertEquals(reservation, result.get());

    }

    @Test
    void shouldThrowWhenBookDoesNotExist()
    {
        String isbn = UUID.randomUUID().toString();

        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member);

        BookNotFoundException e = assertThrows(BookNotFoundException.class,
                () -> libraryService.reserveBook(member.getId(), isbn));

        assertEquals("Book not found.", e.getMessage());
    }

    @Test
    void shouldCancelReservationSuccessfully()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );
        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.now(clock),
                clock
        );

        reservationRepository.save(reservation);

        libraryService.cancelReservation(reservation.getId());

        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        assertEquals(LocalDate.now(clock), reservation.getCancelledAt());

        Optional<Reservation> result = reservationRepository.findById(reservation.getId());
        assertTrue(result.isPresent());
        assertEquals(reservation, result.get());
    }

    @Test
    void shouldThrowWhenReservationDoesNotExist()
    {
        UUID uuid = UUID.randomUUID();

        ReservationNotFoundException e = assertThrows(ReservationNotFoundException.class,
                ()  -> libraryService.cancelReservation(uuid));
        assertEquals("Reservation not found.", e.getMessage());
    }

    @Test
    void shouldRejectNullReservationId()
    {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> libraryService.cancelReservation(null));
        assertEquals("Reservation id cannot be null.", e.getMessage());
    }

    @Test
    void shouldThrowWhenReservationIsAlreadyCancelled()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.now(clock),
                clock
        );

        reservationRepository.save(reservation);

        libraryService.cancelReservation(reservation.getId());

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> libraryService.cancelReservation(reservation.getId()));
        assertEquals("Reservation can't be cancelled when its status is CANCELLED.", e.getMessage());
    }

    @Test
    void shouldBorrowBookUsingJpaBookRepository()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member);

        Book book = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );

        bookRepository.save(book);

        BookCopy bookCopy = new BookCopy(book);
        bookCopyRepository.save(bookCopy);

        Loan loan = libraryService.borrowBook(
                member.getId(),
                book.getIsbn()
        );

        libraryService.returnBook(loan.getId());

        Loan loadedLoan = loanRepository.findById(loan.getId()).orElseThrow();

        BookCopy loadedCopy = bookCopyRepository.findById(bookCopy.getId()).orElseThrow();

        assertEquals(LoanStatus.RETURNED, loadedLoan.getStatus());
        assertEquals(BookCopyStatus.AVAILABLE, loadedCopy.getStatus());
    }

    @Test
    void shouldReserveBookUsingJpaRepositories()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );
        memberRepository.save(member);

        Book book = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );
        bookRepository.save(book);

        Reservation reservation = libraryService.reserveBook(
                member.getId(),
                book.getIsbn()
        );

        Reservation loadedReservation = reservationRepository.findById(reservation.getId()).orElseThrow();

        assertEquals(reservation.getId(), loadedReservation.getId());
        assertEquals(member.getId(), loadedReservation.getMember().getId());
        assertEquals(book.getIsbn(), loadedReservation.getBook().getIsbn());
        assertEquals(ReservationStatus.ACTIVE, loadedReservation.getStatus());
        assertEquals(reservation.getBook().getIsbn(), loadedReservation.getBook().getIsbn());
        assertNull(reservation.getCancelledAt());
    }

    @Test
    void shouldCancelReservationUsingJpaRepositories()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );
        memberRepository.save(member);

        Book book = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );
        bookRepository.save(book);

        Reservation reservation = libraryService.reserveBook(
                member.getId(),
                book.getIsbn()
        );

        libraryService.cancelReservation(reservation.getId());

        Reservation loadedReservation = reservationRepository.findById(reservation.getId()).orElseThrow();

        assertEquals(ReservationStatus.CANCELLED, loadedReservation.getStatus());
        assertNotNull(loadedReservation.getCancelledAt());
    }

    @Test
    void shouldFindBookByIsbn()
    {
        Book book = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );

        bookRepository.save(book);

        Optional<Book> result = libraryService.findBookByIsbn(book.getIsbn());

        assertTrue(result.isPresent());
        assertEquals(book, result.get());
    }

    @Test
    void shouldFindAllBooks()
    {
        Book firstBook = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Book secondBook = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );

        bookRepository.save(firstBook);
        bookRepository.save(secondBook);

        List<Book> result = libraryService.findAllBooks();

        assertEquals(2, result.size());
        assertTrue(result.contains(firstBook));
        assertTrue(result.contains(secondBook));
    }

    @Test
    void shouldFindBookCopiesByIsbn()
    {
        String isbn = "9780134685991";

        Book book = new Book(
                isbn,
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy firstCopy = new BookCopy(book);
        BookCopy secondCopy = new BookCopy(book);

        bookCopyRepository.save(firstCopy);
        bookCopyRepository.save(secondCopy);

        List<BookCopy> copies = libraryService.findBookCopies(isbn);

        assertEquals(2, copies.size());
        assertTrue(copies.contains(firstCopy));
        assertTrue(copies.contains(secondCopy));
    }

    @Test
    void shouldThrowExceptionWhenFindingBookCopiesWithNullIsbn()
    {
        NullPointerException e = assertThrows(NullPointerException.class,
                () ->  libraryService.findBookCopies(null));

        assertEquals("ISBN cannot be null.", e.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenFindingBookCopiesWithBlankIsbn()
    {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () ->  libraryService.findBookCopies(" "));

        assertEquals("ISBN cannot be blank.", e.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenAddingCopyToNonExistingBook()
    {
        String isbn = "9780134685991";

        assertThrows(BookNotFoundException.class, () -> libraryService.addBookCopy(isbn));
    }

    @Test
    void shouldThrowExceptionWhenAddingBookCopyWithNullIsbn()
    {
        NullPointerException e =
        assertThrows(NullPointerException.class, () -> libraryService.addBookCopy(null));

        assertEquals("ISBN cannot be null.", e.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenAddingBookCopyWhithBlankIsbn()
    {
        IllegalArgumentException e =
        assertThrows(IllegalArgumentException.class,
                () -> libraryService.addBookCopy(" "));

        assertEquals("ISBN cannot be blank.", e.getMessage());
    }

    @Test
    void shouldDeleteBookCopy()
    {
        String isbn = "9780134685991";

        Book book = new Book(isbn, "Effective Java", "Joshua Bloch", 2018);
        BookCopy bookCopy = new BookCopy(book);

        bookCopyRepository.save(bookCopy);

        libraryService.deleteBookCopy(bookCopy.getId());

        assertTrue(bookCopyRepository.findById(bookCopy.getId()).isEmpty());
    }

    @Test
    void shouldNotDeleteBorrowedBookCopy()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy bookCopy = new BookCopy(book);
        bookCopy.borrow();
        bookCopyRepository.save(bookCopy);

        assertThrows(InvalidBookCopyStateException.class,
                () -> libraryService.deleteBookCopy(bookCopy.getId()));

        assertTrue(bookCopyRepository.findById(bookCopy.getId()).isPresent());
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingBookCopy()
    {
        UUID copyId = UUID.randomUUID();

        assertThrows(
                BookCopyNotFoundException.class,
                () -> libraryService.deleteBookCopy(copyId)
        );
    }

    @Test
    void shouldNotDeleteBookCopyWhenIsbnDoesNotMatch()
    {
        Book bookA = new Book(
                "9780134685991", "Effective Java", "Joshua Bloch", 2018
        );

        Book bookB = new Book(
                "9780132350884", "Clean Code", "Robert C. Martin", 2008
        );

        BookCopy bookCopy = new BookCopy(bookB);
        bookCopyRepository.save(bookCopy);

        assertThrows(
                IllegalArgumentException.class,
                () -> libraryService.deleteBookCopy(bookA.getIsbn(), bookCopy.getId())
        );

        assertTrue(bookCopyRepository.findById(bookCopy.getId()).isPresent());
    }

    @Test
    void shouldMarkBookCopyAsLost()
    {
        Book book = new Book("9780134685991", "Effective Java", "Joshua Bloch", 2018);
        bookRepository.save(book);

        BookCopy bookCopy = new BookCopy(book);
        bookCopyRepository.save(bookCopy);

        libraryService.markBookCopyAsLost(bookCopy.getId());

        BookCopy updateBookCopy = bookCopyRepository.findById(bookCopy.getId()).orElseThrow();

        assertEquals(BookCopyStatus.LOST, updateBookCopy.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenMarkingNonExistingBookCopyAsLost()
    {
        UUID copyId = UUID.randomUUID();

        assertThrows(
                BookCopyNotFoundException.class,
                    () -> libraryService.markBookCopyAsLost(copyId)
        );
    }

    @Test
    void shouldThrowExceptionWhenMarkingBookCopyAsLostWithNullId()
    {
        NullPointerException e = assertThrows(
                NullPointerException.class, () -> libraryService.markBookCopyAsLost(null)
        );

        assertEquals("Book copy ID cannot be null.", e.getMessage());
    }

    @Test
    void shouldFindReservationById()
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.of(2026,10,19),
                clock
        );

        reservationRepository.save(reservation);

        Reservation foundReservation = libraryService
                .findReservationById(reservation.getId())
                .orElseThrow();

        assertEquals(reservation.getId(), foundReservation.getId());
        assertEquals(member.getId(), foundReservation.getMember().getId());
        assertEquals(book.getIsbn(), foundReservation.getBook().getIsbn());
        assertEquals(ReservationStatus.ACTIVE, foundReservation.getStatus());
    }

    @Test
    void shouldReturnEmptyWhenReservationDoesNotExist()
    {
        UUID reservationId = UUID.randomUUID();

        Optional<Reservation> result = libraryService.findReservationById(reservationId);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenFindingReservationWithNullId()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class, () -> libraryService.findReservationById(null)
        );

        assertEquals("Reservation ID cannot be null.", exception.getMessage());
    }

    @Test
    void shouldFindAllReservations()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book("9780134685991", "Effective Java", "Joshua Bloch", 2018);

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.now(clock),
                clock
        );

        reservationRepository.save(reservation);

        List<Reservation> result = libraryService.findAllReservations();

        assertEquals(1, result.size());
        assertEquals(reservation, result.get(0));
    }

    @Test
    void shouldFindReservationsByMemberId()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.now(clock),
                clock
        );

        reservationRepository.save(reservation);

        List<Reservation> result = libraryService.findReservationsByMemberId(member.getId());

        assertEquals(1, result.size());
        assertEquals(reservation, result.get(0));
    }

    @Test
    void shouldThrowExceptionWhenFindingReservationsWithNullMemberId()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> libraryService.findReservationsByMemberId(null)
        );

        assertEquals("Member ID cannot be null.", exception.getMessage());
    }

    @Test
    void shouldFindReservationsByBookIsbn()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.now(clock),
                clock
        );

        reservationRepository.save(reservation);

        List<Reservation> result = libraryService.findReservationsByBookIsbn(book.getIsbn());

        assertEquals(1, result.size());
        assertEquals(reservation, result.get(0));
    }

    @Test
    void shouldThrowExceptionWhenFindingReservationsWithNullIsbn()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> libraryService.findReservationsByBookIsbn(null)
        );

        assertEquals("ISBN cannot be null.", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenFindingReservationsWithBlankIsbn()
    {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> libraryService.findReservationsByBookIsbn(" ")
        );

        assertEquals("ISBN cannot be blank.", exception.getMessage());
    }

    @Test
    void shouldFulfillReservation()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.now(clock),
                clock
        );

        reservationRepository.save(reservation);

        libraryService.fulfillReservation(reservation.getId());

        Reservation updatedReservation = reservationRepository
                .findById(reservation.getId())
                .orElseThrow();

        assertEquals(ReservationStatus.FULFILLED, updatedReservation.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenFulfillingNonExistentReservation()
    {
        UUID reservationId = UUID.randomUUID();

        ReservationNotFoundException exception = assertThrows(
                ReservationNotFoundException.class,
                () -> libraryService.fulfillReservation(reservationId)
        );

        assertEquals("Reservation not found.", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenFulfillingReservationWithNull()
    {
        NullPointerException e = assertThrows(
                NullPointerException.class,
                () -> libraryService.fulfillReservation(null)
        );

        assertEquals("Reservation ID cannot be null.", e.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenFulfillingCancelledReservation()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.now(clock),
                clock
        );

        reservation.cancel();
        reservationRepository.save(reservation);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> libraryService.fulfillReservation(reservation.getId())
        );

        assertEquals("Reservation cannot be fulfilled when its status is CANCELLED.",
                exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenFulfillingAlreadyFulfilledReservation()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.now(clock),
                clock
        );

        reservation.fulfill();

        reservationRepository.save(reservation);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> libraryService.fulfillReservation(reservation.getId())
        );

        assertEquals("Reservation cannot be fulfilled when its status is FULFILLED.",
                exception.getMessage());
    }

    @Test
    void shouldFindReservationByStatus()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Reservation activeReservation = new Reservation(
                member,
                book,
                LocalDate.now(clock),
                clock
        );

        Reservation cancelledReservation = new Reservation(
                member,
                book,
                LocalDate.now(clock),
                clock
        );

        cancelledReservation.cancel();

        reservationRepository.save(activeReservation);
        reservationRepository.save(cancelledReservation);

        List<Reservation> result =
                libraryService.findReservationsByStatus(ReservationStatus.ACTIVE);

        assertEquals(1, result.size());
        assertEquals(activeReservation, result.get(0));
    }

    @Test
    void shouldThrowExceptionWhenFindingReservationsWithNullStatus()
    {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> libraryService.findReservationsByStatus(null));

        assertEquals("Reservation status cannot be null.", exception.getMessage());
    }

    @Test
    void shouldFindLoanById()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy bookCopy = new BookCopy(book);

        Loan loan = new Loan(
                member,
                bookCopy,
                LocalDate.now(clock),
                LocalDate.now(clock).plusDays(14),
                clock
        );

        loanRepository.save(loan);

        Optional<Loan> result = libraryService.findLoanById(loan.getId());

        assertTrue(result.isPresent());
        assertEquals(loan.getId(), result.get().getId());
        assertEquals(member.getId(), result.get().getMember().getId());
        assertEquals(bookCopy.getId(), result.get().getBookCopy().getId());
        assertEquals(LoanStatus.ACTIVE, result.get().getStatus());
    }

    @Test
    void shouldReturnEmptyWhenLoanDoesNotExist()
    {
        UUID unknownLoanId = UUID.randomUUID();

        Optional<Loan> result = libraryService.findLoanById(unknownLoanId);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindAllLoans()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy firstCopy = new BookCopy(book);
        BookCopy secondCopy = new BookCopy(book);

        Loan firstLoan = new Loan(
                member,
                firstCopy,
                LocalDate.now(clock),
                LocalDate.now(clock).plusDays(14),
                clock
        );

        Loan secondLoan = new Loan(
                member,
                secondCopy,
                LocalDate.now(clock),
                LocalDate.now(clock).plusDays(14),
                clock
        );

        loanRepository.save(firstLoan);
        loanRepository.save(secondLoan);

        List<Loan> result = libraryService.findAllLoans();

        assertEquals(2, result.size());
        assertTrue(result.contains(firstLoan));
        assertTrue(result.contains(secondLoan));
    }

    @Test
    void shouldReturnEmptyListWhenNoLoansExist()
    {
        List<Loan> result = libraryService.findAllLoans();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindLoansByMemberId()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy firstCopy = new BookCopy(book);
        BookCopy secondCopy = new BookCopy(book);

        Loan firstLoan = new Loan(
                member,
                firstCopy,
                LocalDate.now(clock),
                LocalDate.now(clock).plusDays(14),
                clock
        );

        Loan secondLoan = new Loan(
                member,
                secondCopy,
                LocalDate.now(clock),
                LocalDate.now(clock).plusDays(14),
                clock
        );

        loanRepository.save(firstLoan);
        loanRepository.save(secondLoan);

        List<Loan> result = libraryService.findLoansByMemberId(member.getId());

        assertEquals(2, result.size());
        assertTrue(result.contains(firstLoan));
        assertTrue(result.contains(secondLoan));
    }

    @Test
    void shouldNotReturnLoansFromOtherMembers()
    {
        Member firstMember = Member.reconstitute(
                UUID.randomUUID(),
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Member secondMember = Member.reconstitute(
                UUID.randomUUID(),
                "Jane Smith",
                "jane@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Loan firstLoan = new Loan(
                firstMember,
                new BookCopy(book),
                LocalDate.now(clock),
                LocalDate.now(clock).plusDays(14),
                clock
        );

        Loan secondLoan = new Loan(
                secondMember,
                new BookCopy(book),
                LocalDate.now(clock),
                LocalDate.now(clock).plusDays(14),
                clock
        );

        loanRepository.save(firstLoan);
        loanRepository.save(secondLoan);

        List<Loan> result = libraryService.findLoansByMemberId(firstMember.getId());

        assertEquals(1, result.size());
        assertTrue(result.contains(firstLoan));
        assertFalse(result.contains(secondLoan));
    }

    @Test
    void shouldReturnEmptyListWhenMemberHasNoLoans()
    {
        UUID memberId = UUID.randomUUID();

        List<Loan> result = libraryService.findLoansByMemberId(memberId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindLoansByStatus()
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        LocalDate borrowedAt = LocalDate.now(clock);
        LocalDate dueDate = borrowedAt.plusDays(14);

        Loan activeLoan = new Loan(
                member,
                new BookCopy(book),
                borrowedAt,
                dueDate,
                clock
        );

        Loan returnedLoan = new Loan(
                member,
                new BookCopy(book),
                borrowedAt,
                dueDate,
                clock
        );

        returnedLoan.returnLoan();

        loanRepository.save(activeLoan);
        loanRepository.save(returnedLoan);

        List<Loan> result = libraryService.findLoansByStatus(LoanStatus.ACTIVE);

        assertEquals(List.of(activeLoan), result);
    }

    @Test
    void shouldFindReturnedLoansByStatus()
    {

        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        LocalDate borrowedAt = LocalDate.now(clock);
        LocalDate dueDate = borrowedAt.plusDays(14);

        Loan activeLoan = new Loan(
                member,
                new BookCopy(book),
                borrowedAt,
                dueDate,
                clock
        );

        Loan returnedLoan = new Loan(
                member,
                new BookCopy(book),
                borrowedAt,
                dueDate,
                clock
        );

        returnedLoan.returnLoan();

        loanRepository.save(activeLoan);
        loanRepository.save(returnedLoan);

        List<Loan> result = libraryService.findLoansByStatus(LoanStatus.RETURNED);

        assertEquals(List.of(returnedLoan), result);
    }

    @Test
    void shouldReturnEmptyListWhenNoLoansMatchStatus()
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        LocalDate borrowedAt = LocalDate.now(clock);

        Loan activeLoan = new Loan(
                member,
                new BookCopy(book),
                borrowedAt,
                borrowedAt.plusDays(14),
                clock
        );

        loanRepository.save(activeLoan);

        List<Loan> result =
                libraryService.findLoansByStatus(LoanStatus.RETURNED);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnNullStatusWhenFindingLonsByStatus()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> libraryService.findLoansByStatus(null)
        );

        assertEquals("Loan status cannot be null.", exception.getMessage());
    }

    @Test
    void shouldFindLoansByDueDate()
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        LocalDate borrowedAt = LocalDate.now(clock);
        LocalDate dueDate = borrowedAt.plusDays(14);

        Loan loan1 = new Loan(
                member,
                new BookCopy(book),
                borrowedAt,
                dueDate,
                Clock.systemUTC()
        );

        Loan loan2 = new Loan(
                member,
                new BookCopy(book),
                borrowedAt,
                dueDate.plusDays(7),
                Clock.systemUTC()
        );

        loanRepository.save(loan1);
        loanRepository.save(loan2);

        List<Loan> result =
                libraryService.findLoansByDueDate(dueDate);

        assertEquals(List.of(loan1), result);
    }

    @Test
    void shouldFindMultipLoansByDueDate()
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        LocalDate borrowedAt = LocalDate.now(clock);
        LocalDate dueDate = borrowedAt.plusDays(14);

        Loan loan1 = new Loan(
                member,
                new BookCopy(book),
                borrowedAt,
                dueDate,
                clock
        );

        Loan loan2 = new Loan(
                member,
                new BookCopy(book),
                borrowedAt,
                dueDate,
                clock
        );

        loanRepository.save(loan1);
        loanRepository.save(loan2);

        List<Loan> result = libraryService.findLoansByDueDate(dueDate);

        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(loan1, loan2)));
    }

    @Test
    void shouldReturnEmptyListWhenNoLoansMatchDueDate()
    {
        LocalDate dueDate = LocalDate.now(clock).plusDays(14);

        List<Loan> result = libraryService.findLoansByDueDate(dueDate);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectNullDueDateWhenFindingLoansByDueDate()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> libraryService.findLoansByDueDate(null)
        );

        assertEquals("Due date cannot be null.", exception.getMessage());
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

        List<Loan> result = libraryService.findOverdueLoans();

        assertEquals(List.of(overdueLoan), result);
    }

    @Test
    void shouldFindMultipleOverdueLoans()
    {
        LocalDate today = LocalDate.now(clock);

        Loan firstLoan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        Loan secondLoan = createLoan(
                today.minusDays(20),
                today.minusDays(5)
        );

        loanRepository.save(firstLoan);
        loanRepository.save(secondLoan);

        List<Loan> result = libraryService.findOverdueLoans();

        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(firstLoan, secondLoan)));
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

        List<Loan> result = libraryService.findOverdueLoans();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldUseInjectedClockWhenFindingOverdueLoans()
    {
        LocalDate today = LocalDate.now(clock);

        Loan loanDueToday = createLoan(
                today.minusDays(14),
                today
        );

        Loan overdueLoan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        loanRepository.save(loanDueToday);
        loanRepository.save(overdueLoan);

        List<Loan> result = libraryService.findOverdueLoans();

        assertEquals(1, result.size());
        assertEquals(List.of(overdueLoan), result);
    }

    @Test
    void shouldRegisterMember()
    {
        String name = "John Smith";
        String email = "john@example.com";
        MemberType type = MemberType.STANDARD;

        Member member = libraryService.registerMember(
                name,
                email,
                type
        );

        assertNotNull(member);
        assertNotNull(member.getId());
        assertEquals(name, member.getName());
        assertEquals(email, member.getEmail());
        assertEquals(type, member.getType());

        assertTrue(memberRepository.findById(member.getId()).isPresent());
    }

    @Test
    void shouldRejectMemberRegistrationWithNullName()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> libraryService.registerMember(null,
                        "john@example.com",
                        MemberType.STANDARD)
        );

        assertEquals("Name cannot be null.", exception.getMessage());
    }

    @Test
    void shouldRejectMemberRegistrationWithBlankName()
    {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> libraryService.registerMember(
                        "   ",
                        "john@example.com",
                        MemberType.STANDARD
                )
        );

        assertEquals("Name cannot be blank.", exception.getMessage());
    }

    @Test
    void shouldRejectMemberRegistrationWithNullEmail()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> libraryService.registerMember(
                        "John Smith",
                        null,
                        MemberType.STANDARD
                )
        );

        assertEquals("Email cannot be null.", exception.getMessage());
    }

    @Test
    void shouldRejectMemberRegistrationWithBlankEmail()
    {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> libraryService.registerMember(
                        "John Smith",
                        "   ",
                        MemberType.STANDARD
                )
        );

        assertEquals("Email cannot be blank.", exception.getMessage());
    }

    @Test
    void shouldRejectMemberRegistrationWithNullMemberType()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> libraryService.registerMember(
                        "John Smith",
                        "john@example.com",
                        null
                )
        );

        assertEquals("Member type cannot be null.", exception.getMessage());
    }

    @Test
    void shouldRejectMemberRegistrationWithInvalidEmailFormat()
    {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> libraryService.registerMember(
                        "John Smith",
                        "invalid-email",
                        MemberType.STANDARD
                )
        );

        assertEquals("Email format is invalid.", exception.getMessage());
    }

    private Loan createLoan(LocalDate borrowedAt, LocalDate dueDate)
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy bookCopy = new BookCopy(book);

        return new Loan(
                member,
                bookCopy,
                borrowedAt,
                dueDate,
                clock
        );
    }
}