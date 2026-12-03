package com.mody.library.service;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.enums.LoanStatus;
import com.mody.library.enums.MemberType;
import com.mody.library.enums.ReservationStatus;
import com.mody.library.exception.*;
import com.mody.library.model.*;
import com.mody.library.policy.BorrowingPolicy;
import com.mody.library.repository.*;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class LibraryServiceImpl implements LibraryService
{
    private final MemberRepository memberRepository;
    private final BookCopyRepository bookCopyRepository;
    private final BookRepository bookRepository;
    private final ReservationRepository reservationRepository;
    private final LoanRepository loanRepository;
    private final BorrowingPolicy borrowingPolicy;
    private final Clock clock;

    public LibraryServiceImpl(
            MemberRepository memberRepository,
            BookCopyRepository bookCopyRepository,
            BookRepository bookRepository,
            ReservationRepository reservationRepository,
            LoanRepository loanRepository,
            BorrowingPolicy borrowingPolicy,
            Clock clock)
    {
        this.memberRepository = memberRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.bookRepository = bookRepository;
        this.reservationRepository = reservationRepository;
        this.loanRepository = loanRepository;
        this.borrowingPolicy = borrowingPolicy;
        this.clock = clock;
    }

    @Override
    public Loan borrowBook(UUID memberId, String isbn)
    {
        Objects.requireNonNull(memberId, "Member id cannot be null.");
        Objects.requireNonNull(isbn, "ISBN cannot be null.");

        if (isbn.isBlank()) { throw new IllegalArgumentException("ISBN cannot be blank."); }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException("Member not found."));

        BookCopy bookCopy = bookCopyRepository.findAvailableByBookIsbn(isbn)
                .orElseThrow(() -> new BookNotAvailableException("Book is not available."));

        if (!borrowingPolicy.canBorrow(member, bookCopy))
        {
            throw new BookCannotBeBorrowedException("Book copy cannot be borrowed.");
        }

        bookCopy.borrow();
        bookCopyRepository.save(bookCopy);

        LocalDate borrowedAt = LocalDate.now(clock);
        LocalDate dueDate = borrowedAt.plusDays(14);

        Loan loan = new Loan(member, bookCopy, borrowedAt, dueDate, clock);

        loanRepository.save(loan);

        return loan;
    }

    @Override
    public void returnBook(UUID loanId)
    {
        Objects.requireNonNull(loanId, "Loan id cannot be null.");

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan id not found."));

        if (loan.getStatus() != LoanStatus.ACTIVE)
        {
            throw new IllegalStateException(
                    "Loan has already been returned."
            );
        }

        loan.getBookCopy().returnCopy();
        bookCopyRepository.save(loan.getBookCopy());

        loan.returnLoan();
        loanRepository.save(loan);
    }

    @Override
    public Reservation reserveBook(UUID memberId, String isbn)
    {
        Objects.requireNonNull(memberId, "Member id cannot be null.");
        Objects.requireNonNull(isbn, "ISBN cannot be null.");
        if (isbn.isBlank()) { throw new IllegalArgumentException("ISBN cannot be blank."); }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() ->  new MemberNotFoundException("Member not found."));

        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book not found."));

        LocalDate reservedAt = LocalDate.now(clock);

        Reservation reservation = new Reservation(member, book, reservedAt, clock);
        reservationRepository.save(reservation);

        return reservation;
    }

    @Override
    public void cancelReservation(UUID reservationId)
    {
        Objects.requireNonNull(
                reservationId,
                "Reservation id cannot be null.");

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() ->  new ReservationNotFoundException("Reservation not found."));

        reservation.cancel();
        reservationRepository.save(reservation);
    }

    @Override
    public Optional<Book> findBookByIsbn(String isbn)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");
        if (isbn.isBlank()) { throw new IllegalArgumentException("ISBN cannot be blank."); }

        return bookRepository.findByIsbn(isbn);
    }

    @Override
    public List<Book> findAllBooks()
    {
        return bookRepository.findAll();
    }

    @Override
    public List<BookCopy> findBookCopies(String isbn)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");

        if (isbn.isBlank()) { throw new IllegalArgumentException("ISBN cannot be blank."); }

        return bookCopyRepository.findByBookIsbn(isbn);
    }

    @Override
    public BookCopy addBookCopy(String isbn)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");

        if (isbn.isBlank())
        {
            throw new IllegalArgumentException("ISBN cannot be blank.");
        }

        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book not found."));

        BookCopy bookCopy = new BookCopy(book);
        bookCopyRepository.save(bookCopy);

        return bookCopy;
    }

    @Override
    public void deleteBookCopy(UUID copyId)
    {
        Objects.requireNonNull(copyId, "Book copy ID cannot be null.");

        BookCopy bookCopy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new BookCopyNotFoundException("Book copy not found."));

        if (bookCopy.getStatus() != BookCopyStatus.AVAILABLE)
        {
            throw new InvalidBookCopyStateException(
                    "Book copy cannot be deleted when its status is " + bookCopy.getStatus() + ".");
        }

        bookCopyRepository.delete(copyId);
    }

    @Override
    public void deleteBookCopy(String isbn, UUID copyId)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");
        Objects.requireNonNull(copyId, "Book copy ID cannot be null.");

        if (isbn.isBlank())
        {
            throw new IllegalArgumentException("ISBN cannot be blank.");
        }

        BookCopy bookCopy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new BookCopyNotFoundException("Book copy not found."));

        if (!bookCopy.getBook().getIsbn().equals(isbn))
        {
            throw new IllegalArgumentException("Book copy does not belong to the specified book.");
        }

        if (bookCopy.getStatus() != BookCopyStatus.AVAILABLE)
        {
            throw new InvalidBookCopyStateException(
                    "Book copy cannot be deleted when its stattus is " +  bookCopy.getStatus() + "."
            );
        }

        bookCopyRepository.delete(copyId);
    }

    @Override
    public void markBookCopyAsLost(UUID copyId)
    {
        Objects.requireNonNull(copyId, "Book copy ID cannot be null.");

        BookCopy bookCopy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new BookCopyNotFoundException("Book copy not found."));

        bookCopy.markAsLost();

        bookCopyRepository.save(bookCopy);
    }

    @Override
    public Optional<Reservation> findReservationById(UUID reservationId)
    {
        Objects.requireNonNull(reservationId, "Reservation ID cannot be null.");

        return reservationRepository.findById(reservationId);
    }

    @Override
    public List<Reservation> findAllReservations()
    {
        return reservationRepository.findAll();
    }

    @Override
    public List<Reservation> findReservationsByMemberId(UUID memberId)
    {
        Objects.requireNonNull(memberId, "Member ID cannot be null.");
        return reservationRepository.findByMemberId(memberId);
    }

    @Override
    public List<Reservation> findReservationsByBookIsbn(String isbn)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");

        if (isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN cannot be blank.");
        }

        return reservationRepository.findByBookIsbn(isbn);
    }

    @Override
    public void fulfillReservation(UUID reservationId)
    {
        Objects.requireNonNull(reservationId, "Reservation ID cannot be null.");

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found."));

        reservation.fulfill();
        reservationRepository.save(reservation);
    }

    @Override
    public List<Reservation> findReservationsByStatus(ReservationStatus status)
    {
        Objects.requireNonNull(status, "Reservation status cannot be null.");

        return reservationRepository.findAllByStatus(status);
    }

    @Override
    public Optional<Loan> findLoanById(UUID loanId)
    {
        Objects.requireNonNull(loanId, "Loan ID cannot be null.");

        return loanRepository.findById(loanId);
    }

    @Override
    public List<Loan> findAllLoans()
    {
        return loanRepository.findAll();
    }

    @Override
    public List<Loan> findLoansByStatus(LoanStatus status)
    {
        Objects.requireNonNull(status, "Loan status cannot be null.");

        return loanRepository.findByStatus(status);
    }

    @Override
    public List<Loan> findLoansByMemberId(UUID memberId)
    {
        Objects.requireNonNull(memberId, "Member ID cannot be null.");

        return loanRepository.findByMemberId(memberId);
    }

    @Override
    public List<Loan> findLoansByDueDate(LocalDate dueDate)
    {
        Objects.requireNonNull(dueDate, "Due date cannot be null.");

        return loanRepository.findByDueDate(dueDate);
    }

    @Override
    public List<Loan> findOverdueLoans()
    {
        return loanRepository.findOverdueLoans(LocalDate.now(clock));
    }

    @Override
    public Member registerMember(String name, String email, MemberType type)
    {
        Member member = new Member(name, email, type);

        if (memberRepository.existsByEmail(member.getEmail()))
        {
            throw new DuplicateMemberEmailException("Email is already registered.");
        }

        memberRepository.save(member);

        return member;
    }

}
