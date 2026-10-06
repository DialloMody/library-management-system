package com.mody.library.libraryService.persistence.mapper;

import com.mody.library.enums.MemberType;
import com.mody.library.enums.ReservationStatus;
import com.mody.library.model.Book;
import com.mody.library.model.Member;
import com.mody.library.model.Reservation;
import com.mody.library.persistence.entity.BookEntity;
import com.mody.library.persistence.entity.MemberEntity;
import com.mody.library.persistence.entity.ReservationEntity;
import com.mody.library.persistence.objectmapper.BookMapper;
import com.mody.library.persistence.objectmapper.MemberMapper;
import com.mody.library.persistence.objectmapper.ReservationMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ReservationMapperTest
{
    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    private Clock clock;

    @BeforeEach
    void setUp()
    {

        clock = Clock.fixed(
                Instant.parse("2026-08-28T10:00:00Z"),
                ZoneOffset.UTC
        );
    }

    @Test
    void shouldMapReservationToReservationEntity()
    {
        Book book = new Book("9780134685991","Effective Java", "Joshua Bloch", 2018);

        Member member = Member.reconstitute( UUID.randomUUID(),
                "john smith","john@example.com", MemberType.STANDARD);

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.of(2026,8,24),
                clock
        );

        ReservationEntity reservationEntity = reservationMapper.toEntity(reservation);

        assertEquals(reservation.getId(), reservationEntity.getId());

        assertEquals(book.getIsbn(), reservationEntity.getBook().getIsbn());
        assertEquals(book.getTitle(), reservationEntity.getBook().getTitle());
        assertEquals(book.getAuthor(), reservationEntity.getBook().getAuthor());
        assertEquals(book.getPublicationYear(), reservationEntity.getBook().getPublicationYear());

        assertEquals(member.getId(), reservationEntity.getMember().getId());
        assertEquals(member.getEmail(), reservationEntity.getMember().getEmail());
        assertEquals(member.getName(), reservationEntity.getMember().getName());
    }


    @Test
    void shouldMapReservationEntityToReservation()
    {
        UUID memberId = UUID.randomUUID();

        MemberEntity memberEntity = new MemberEntity(
                memberId,
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );

        BookEntity bookEntity = new BookEntity(
                "978-1234567890",
                "Clean Code",
                "Robert C. Martin",
                2008
        );

        Reservation reservation = Reservation.reconstruct(
                UUID.randomUUID(),
                memberMapper.toDomain(memberEntity) ,
                bookMapper.toDomain(bookEntity) ,
                LocalDate.of(2026,8,29),
                ReservationStatus.ACTIVE,
                null,
                clock

        );

        ReservationEntity reservationEntity = reservationMapper.toEntity(reservation);

        assertEquals(reservation.getId(), reservationEntity.getId());

        assertEquals(memberId, reservationEntity.getMember().getId());
        assertEquals(memberEntity.getEmail(), reservationEntity.getMember().getEmail());
        assertEquals(memberEntity.getName(), reservationEntity.getMember().getName());
        assertEquals(MemberType.STANDARD, reservationEntity.getMember().getType());

        assertEquals(bookEntity.getIsbn(), reservationEntity.getBook().getIsbn());
        assertEquals(bookEntity.getTitle(), reservationEntity.getBook().getTitle());
        assertEquals(bookEntity.getAuthor(), reservationEntity.getBook().getAuthor());
        assertEquals(bookEntity.getPublicationYear(), reservationEntity.getBook().getPublicationYear());

    }

    @Test
    void shouldRejectNullReservationEntity()
    {
        assertThrows(NullPointerException.class, () -> reservationMapper.toEntity(null) );
    }

    @Test
    void shoulRejectNullReservation()
    {
        assertThrows(NullPointerException.class, () -> reservationMapper.toDomain(null));
    }
}
