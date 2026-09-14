package com.mody.library.service;

import com.mody.library.model.Loan;
import com.mody.library.model.Reservation;

import java.util.UUID;

public interface LibraryService
{
    Loan borrowBook(UUID memberId, String isbn);

    void returnBook(UUID loanId);

    Reservation reserveBook(UUID memberId, String isbn);

    void cancelReservation(UUID reservationId);
}
