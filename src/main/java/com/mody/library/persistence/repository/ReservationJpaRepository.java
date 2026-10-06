package com.mody.library.persistence.repository;

import com.mody.library.enums.ReservationStatus;
import com.mody.library.model.Reservation;
import com.mody.library.persistence.entity.ReservationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationJpaRepository extends JpaRepository<ReservationEntity, UUID>
{
    List<ReservationEntity> findAllByStatus(ReservationStatus status);

    List<ReservationEntity> findByMember_Id(UUID memberId);

    List<ReservationEntity> findByBook_Isbn(String bookIsbn);

}
