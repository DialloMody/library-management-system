package com.mody.library.model;

import com.mody.library.enums.MemberType;
import com.mody.library.enums.ReservationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ReservationTest
{
    private Clock clock;

    @BeforeEach()
    void setUp()
    {
        clock = Clock.fixed(
                Instant.parse("2026-08-28T10:00:00Z"),
                ZoneOffset.UTC
        );
    }

    @Test
    void shouldCreateReservation()
    {
        Book book = new Book("9780134685991","Effective Java", "Joshua Bloch", 2018);
        Member member = Member.reconstitute( UUID.randomUUID(),"john smith","john@example.com", MemberType.STANDARD);
        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.of(2026,8,24),
                clock
        );

        assertNotNull(reservation.getId());
        assertEquals(member,reservation.getMember());
        assertEquals(book,reservation.getBook());
        assertEquals(LocalDate.of(2026,8,24), reservation.getReservedAt());
        assertNull(reservation.getCancelledAt());
        assertEquals(ReservationStatus.ACTIVE, reservation.getStatus());
    }

    @Test
    void shouldRejectNullMember()
    {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new Reservation(
                        null,
                        createBook(),
                        LocalDate.of(2026,8,24),
                        clock
                ));

        assertEquals("Member cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullBook()
    {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new Reservation(
                        createMember(),
                        null,
                        LocalDate.of(2026,8,24),
                        clock
                ));

        assertEquals("Book cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullReservedAt()
    {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new Reservation(
                        createMember(),
                        createBook(),
                        null,
                        clock
                ));

        assertEquals("Reserved date cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullClock()
    {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new Reservation(
                        createMember(),
                        createBook(),
                        LocalDate.of(2026,8,24),
                        null
                ));

        assertEquals("Clock cannot be null.", e.getMessage());
    }

    @Test
    void shouldCancelActiveReservation()
    {
        Reservation reservation = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,8,24),
                clock
        );

        reservation.cancel();

        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        assertEquals(LocalDate.of(2026,8,24), reservation.getReservedAt());
    }

    @Test
    void shouldNotCancelCancelledReservation()
    {
        Reservation reservation = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,8,24),
                clock
        );
        reservation.cancel();

        IllegalStateException e = assertThrows(IllegalStateException.class,
                reservation::cancel);

        assertEquals("Reservation can't be cancelled when its status is CANCELLED.", e.getMessage());
    }

    @Test
    void shouldNotCancelFulfilledReservation()
    {
        Reservation reservation = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,8,24),
                clock
        );
        reservation.fulfill();

        IllegalStateException e = assertThrows(IllegalStateException.class,
                reservation::cancel);

        assertEquals("Reservation can't be cancelled when its status is FULFILLED.", e.getMessage());
    }

    @Test
    void shouldFulfillActiveReservation()
    {
        Reservation reservation = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,8,24),
                clock
        );

        reservation.fulfill();

        assertEquals(ReservationStatus.FULFILLED, reservation.getStatus());
    }

    @Test
    void shouldNotFulfillCancelledReservation()
    {
        Reservation reservation = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,8,24),
                clock
        );

        reservation.cancel();

        IllegalStateException e = assertThrows(IllegalStateException.class,
                reservation::fulfill);

        assertEquals("Reservation cannot be fulfilled when its status is CANCELLED.", e.getMessage());
    }

    @Test
    void shouldNotFulfillFulfilledReservation()
    {
        Reservation reservation = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,8,24),
                clock
        );

        reservation.fulfill();

        IllegalStateException e =  assertThrows(IllegalStateException.class,
                reservation::fulfill);
        assertEquals("Reservation cannot be fulfilled when its status is FULFILLED.", e.getMessage());
    }


    @Test
    void shouldGenerateDifferentIdsForDifferentReservations()
    {
        Reservation reservation1 = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,8,24),
                clock
        );

        Reservation reservation2 = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,8,24),
                clock
        );

        assertNotEquals(reservation1.getId(), reservation2.getId());
    }

    @Test
    void shouldNotConsiderDifferentReservationsEqual()
    {
        Reservation reservation1 = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,8,24),
                clock
        );

        Reservation reservation2 = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,8,24),
                clock
        );

        assertNotEquals(reservation1, reservation2);
    }

    @Test
    void shouldConsiderReservationEqualToItself()
    {
        Reservation reservation = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,8,24),
                clock
        );

        assertEquals(reservation, reservation);
    }

    @Test
    void shouldNotConsiderReservationEqualToNull()
    {
        Reservation reservation = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,8,24),
                clock
        );

        assertNotEquals(null, reservation);
    }


    private Book createBook()
    {
        return new Book("9780134685991","Effective Java", "Joshua Bloch", 2018);
    }

    private BookCopy createBookCopy()
    {
        return new BookCopy(createBook());
    }

    private Member createMember()
    {
        return Member.reconstitute(UUID.randomUUID(),"john smith","john@example.com", MemberType.STANDARD);
    }

}
