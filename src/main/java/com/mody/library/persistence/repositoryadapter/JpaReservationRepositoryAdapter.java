package com.mody.library.persistence.repositoryadapter;

import com.mody.library.enums.ReservationStatus;
import com.mody.library.model.Reservation;
import com.mody.library.persistence.objectmapper.ReservationMapper;
import com.mody.library.persistence.repository.ReservationJpaRepository;
import com.mody.library.repository.ReservationRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaReservationRepositoryAdapter implements ReservationRepository
{
    private final ReservationJpaRepository reservationRepository;
    private final ReservationMapper reservationMapper;

    public JpaReservationRepositoryAdapter(ReservationJpaRepository reservationRepository, ReservationMapper reservationMapper)
    {
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
    }

    @Override
    public void save(Reservation reservation)
    {
        Objects.requireNonNull(reservation, "Reservation cannot be null.");
        reservationRepository.save(reservationMapper.toEntity(reservation));
    }

    @Override
    public List<Reservation> findAll()
    {
        return reservationRepository.findAll().stream().map(reservationMapper::toDomain).toList();
    }

    @Override
    public Optional<Reservation> findById(UUID id)
    {
        Objects.requireNonNull(id, "Reservation Id cannot be null.");
        return reservationRepository.findById(id).map(reservationMapper::toDomain);
    }

    @Override
    public List<Reservation> findAllByStatus(ReservationStatus status)
    {
        Objects.requireNonNull(status, "Reservation Status cannot be null.");
        return reservationRepository.findAllByStatus(status).stream().map(reservationMapper::toDomain).toList();
    }

    @Override
    public List<Reservation> findByMemberId(UUID memberId)
    {
        Objects.requireNonNull(memberId, "Member Id cannot be null.");
        return reservationRepository.findByMember_Id(memberId).stream().map(reservationMapper::toDomain).toList();
    }

    @Override
    public List<Reservation> findByBookIsbn(String isbn)
    {
        Objects.requireNonNull(isbn, "Reservation ISBN cannot be null.");

        if (isbn.isBlank()) { throw new IllegalArgumentException("Reservation ISBN cannot be blank."); }

        return reservationRepository.findByBook_Isbn(isbn).stream().map(reservationMapper::toDomain).toList();
    }
}
