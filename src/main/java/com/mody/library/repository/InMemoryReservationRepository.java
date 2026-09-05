package com.mody.library.repository;

import com.mody.library.enums.ReservationStatus;
import com.mody.library.model.Reservation;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryReservationRepository implements ReservationRepository
{
    private final Map<UUID, Reservation> reservations = new HashMap<>();

    @Override
    public void save(Reservation reservation)
    {
        Objects.requireNonNull(reservation, "Reservation cannot be null.");
        reservations.put(reservation.getId(), reservation);
    }

    @Override
    public List<Reservation> findAll()
    {
        return List.copyOf(reservations.values());
    }

    @Override
    public Optional<Reservation> findById(UUID id)
    {
        Objects.requireNonNull(id, "Reservation ID cannot be null.");
        return Optional.ofNullable(reservations.get(id));
    }

    @Override
    public List<Reservation> findAllByStatus(ReservationStatus status)
    {
        Objects.requireNonNull(status, "Reservation status cannot be null.");

        return reservations.values().stream()
                .filter(reservation -> reservation.getStatus() == status)
                .toList();
    }

    @Override
    public List<Reservation> findByMemberId(UUID memberId)
    {
        Objects.requireNonNull(memberId, "Member ID cannot be null.");

        return reservations.values().stream()
                .filter(reservation -> reservation.getMember().getId().equals(memberId))
                .toList();
    }

    @Override
    public List<Reservation> findByBookIsbn(String isbn)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");

        if (isbn.isBlank())
        {
            throw new IllegalArgumentException("ISBN cannot be blank.");
        }

        return reservations.values().stream()
                .filter(reservation -> reservation.getBook().getIsbn().equals(isbn))
                .toList();
    }


}
