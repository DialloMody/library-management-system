package com.mody.library.persistence.objectmapper;

import com.mody.library.model.Book;
import com.mody.library.model.Member;
import com.mody.library.model.Reservation;
import com.mody.library.persistence.entity.BookEntity;
import com.mody.library.persistence.entity.MemberEntity;
import com.mody.library.persistence.entity.ReservationEntity;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.Objects;

@Component
public class ReservationMapper
{
    private final MemberMapper memberMapper;
    private final BookMapper bookMapper;
    private final Clock clock;

    public ReservationMapper(
            MemberMapper memberMapper,
            BookMapper bookMapper,
            Clock clock)
    {
        this.memberMapper = memberMapper;
        this.bookMapper = bookMapper;
        this.clock = clock;
    }

    public ReservationEntity toEntity(Reservation reservation)
    {
        Objects.requireNonNull(
                reservation,
                "Reservation object must not be null."
        );

        MemberEntity memberEntity =
                memberMapper.toEntity(reservation.getMember());

        BookEntity bookEntity =
                bookMapper.toEntity(reservation.getBook());

        return new ReservationEntity(
                reservation.getId(),
                memberEntity,
                bookEntity,
                reservation.getReservedAt(),
                reservation.getStatus(),
                reservation.getCancelledAt()
        );
    }

    public Reservation toDomain(ReservationEntity reservationEntity)
    {
        Objects.requireNonNull(
                reservationEntity,
                "Reservation entity must not be null."
        );

        Member member =
                memberMapper.toDomain(reservationEntity.getMember());

        Book book =
                bookMapper.toDomain(reservationEntity.getBook());

        return Reservation.reconstruct(
                reservationEntity.getId(),
                member,
                book,
                reservationEntity.getReservedAt(),
                reservationEntity.getStatus(),
                reservationEntity.getCancelledAt(),
                clock
        );
    }
}
