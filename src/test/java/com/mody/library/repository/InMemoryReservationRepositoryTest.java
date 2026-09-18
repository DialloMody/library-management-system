package com.mody.library.repository;

import com.mody.library.enums.MemberType;
import com.mody.library.enums.ReservationStatus;
import com.mody.library.model.Book;
import com.mody.library.model.Loan;
import com.mody.library.model.Member;
import com.mody.library.model.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.text.html.Option;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryReservationRepositoryTest
{
    private InMemoryReservationRepository repository;
    private Clock clock;

    @BeforeEach
    public void init()
    {
        repository = new InMemoryReservationRepository();
        clock = Clock.fixed(
                Instant.parse("2026-08-28T10:00:00Z"),
                ZoneOffset.UTC);
    }

    @Test
    void shouldCreateReservation()
    {
        Reservation reservation = createReservation();

        repository.save(reservation);
        List<Reservation> reservations = repository.findAll();

        assertEquals(1,  reservations.size());
        assertTrue(reservations.contains(reservation));
    }

    @Test
    void shouldReturnAllReservations()
    {
        Reservation reservation1 = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,9,1),
                clock
        );

        Reservation reservation2 = new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,9,2),
                clock
        );

        repository.save(reservation1);
        repository.save(reservation2);

        List<Reservation> reservations = repository.findAll();

        assertEquals(2,  reservations.size());
        assertTrue(reservations.contains(reservation1));
        assertTrue(reservations.contains(reservation2));
    }

    @Test
    void shouldReturnUnmodifiableListFromFindAll()
    {
        repository.save(createReservation());

        List<Reservation> result = repository.findAll();

        assertThrows(
                UnsupportedOperationException.class,
                result::clear
        );
    }



    @Test
    void shouldFindReservationById()
    {
        Reservation reservation = createReservation();

        repository.save(reservation);
        Optional<Reservation> result = repository.findById(reservation.getId());

        assertTrue(result.isPresent());
    }

    @Test
    void shouldFindReservationByStatus()
    {
        Reservation reservation1 = createReservation();
        Reservation reservation2 = createReservation();
        reservation1.cancel();

        repository.save(reservation1);
        repository.save(reservation2);
        List<Reservation> reservations = repository.findAll();

        assertEquals(2, reservations.size());

        List<Reservation> result = repository.findAllByStatus(ReservationStatus.ACTIVE);

        assertEquals(1, result.size());
        assertEquals(reservation2, result.get(0));
    }

    @Test
    void shouldFindReservationsByMemberId()
    {
        Reservation reservation = createReservation();

        repository.save(reservation);
        List<Reservation> reservations = repository.findByMemberId(reservation.getMember().getId());

        assertEquals(1, reservations.size());
        assertTrue(reservations.contains(reservation));
    }

    @Test
    void shouldFindReservationsByBookIsbn()
    {
        Reservation reservation = createReservation();
        repository.save(reservation);
        List<Reservation> reservations = repository.findByBookIsbn(reservation.getBook().getIsbn());
        assertEquals(1, reservations.size());
        assertTrue(reservations.contains(reservation));
    }

    @Test
    void shouldReturnEmptyWhenNoReservationMatchesReservationId()
    {
        Optional<Reservation> result = repository.findById(UUID.randomUUID());
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenNoReservationMatchesMemberId()
    {
        repository.save(createReservation());

        List<Reservation> reservations = repository.findByMemberId(UUID.randomUUID());

        assertTrue(reservations.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenNoReservationMatchesBookIsbn()
    {
        repository.save(createReservation());

        List<Reservation> reservations = repository.findByBookIsbn("0000000000");

        assertTrue(reservations.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenNoReservationMatchesStatus()
    {
        Reservation reservation = createReservation();
        reservation.cancel();

        repository.save(reservation);

        List<Reservation> result = repository.findAllByStatus(ReservationStatus.ACTIVE);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectNullReservationWhenSaving()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.save(null));
        assertEquals("Reservation cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullReservationWhenFindingById()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.findById(null));
        assertEquals("Reservation ID cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullReservationWhenFindingByMemberId()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.findByMemberId(null));
        assertEquals("Member ID cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullReservationStatusWhenFindingByStatus()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.findAllByStatus(null));
        assertEquals("Reservation status cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullReservationWhenFindingByBookIsbn()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.findByBookIsbn(null));
        assertEquals("ISBN cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectBlankIsbnWhenFindingByBookIsbn()
    {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> repository.findByBookIsbn(""));
        assertEquals("ISBN cannot be blank.", e.getMessage());
    }

    private Book createBook()
    {
        return new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018);
    }

    private Member createMember()
    {
        return Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD
        );
    }

    private Reservation createReservation()
    {
        return new Reservation(
                createMember(),
                createBook(),
                LocalDate.of(2026,9,1),
                clock
        );
    }
}
