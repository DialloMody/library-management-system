package com.mody.library.repository;

import com.mody.library.enums.ReservationStatus;
import com.mody.library.model.Reservation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository
{
    void save(Reservation reservation);

    List<Reservation> findAll();

    Optional<Reservation> findById(UUID id);

    List<Reservation> findAllByStatus(ReservationStatus status);

    List<Reservation> findByMemberId(UUID memberId);

    List<Reservation> findByBookIsbn(String isbn);
}
