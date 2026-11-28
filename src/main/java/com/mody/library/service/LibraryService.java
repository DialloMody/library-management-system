package com.mody.library.service;

import com.mody.library.controller.dto.BookResponse;
import com.mody.library.enums.LoanStatus;
import com.mody.library.enums.ReservationStatus;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.model.Loan;
import com.mody.library.model.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LibraryService
{
    Loan borrowBook(UUID memberId, String isbn);

    void returnBook(UUID loanId);

    Reservation reserveBook(UUID memberId, String isbn);

    void cancelReservation(UUID reservationId);

    Optional<Book> findBookByIsbn(String isbn);

    List<Book> findAllBooks();

    List<BookCopy> findBookCopies(String isbn);

    BookCopy addBookCopy(String isbn);

    void deleteBookCopy(UUID copyId);

    void deleteBookCopy(String isbn, UUID copyId);

    void markBookCopyAsLost(UUID copyId);

    Optional<Reservation> findReservationById(UUID id);

    List<Reservation> findAllReservations();

    List<Reservation> findReservationsByMemberId(UUID memberId);

    List<Reservation> findReservationsByBookIsbn(String isbn);

    void fulfillReservation(UUID reservationId);

    List<Reservation> findReservationsByStatus(ReservationStatus status);

    Optional<Loan> findLoanById(UUID loanId);

    List<Loan> findAllLoans();

    List<Loan> findLoansByStatus(LoanStatus status);

    List<Loan> findLoansByMemberId(UUID memberId);

    List<Loan> findLoansByDueDate(LocalDate dueDate);

    List<Loan> findOverdueLoans();
}
