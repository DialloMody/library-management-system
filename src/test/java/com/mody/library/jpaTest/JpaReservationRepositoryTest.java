package com.mody.library.jpaTest;

import com.mody.library.enums.MemberType;
import com.mody.library.enums.ReservationStatus;
import com.mody.library.model.Book;
import com.mody.library.model.Member;
import com.mody.library.model.Reservation;
import com.mody.library.persistence.objectmapper.*;
import com.mody.library.persistence.repository.*;
import com.mody.library.persistence.repositoryadapter.*;
import com.mody.library.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class JpaReservationRepositoryTest
{
    private ReservationRepository reservationRepository;

    @Autowired
    private ReservationMapper mapper;

    @Autowired
    private ReservationJpaRepository reservationJpaRepository;

    @Autowired
    private LoanJpaRepository loanJpaRepository;

    private BookCopyRepository bookCopyRepository;

    @Autowired
    private BookCopyJpaRepository bookCopyJpaRepository;

    @Autowired
    private BookCopyMapper bookCopyMapper;

    private BookRepository bookRepository;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private BookJpaRepository bookJpaRepository;

    private MemberRepository memberRepository;

    @Autowired
    private MemberJpaRepository memberJpaRepository;

    @Autowired
    private MemberMapper memberMapper;

    private Clock clock;

    @Autowired
    private ReservationMapper reservationMapper;

    @BeforeEach
    void setUp()
    {
        reservationRepository = new JpaReservationRepositoryAdapter(reservationJpaRepository, reservationMapper);
        bookCopyRepository = new JpaBookCopyRepositoryAdapter(bookCopyJpaRepository,  bookCopyMapper);
        bookRepository = new JpaBookRepositoryAdapter(bookJpaRepository, bookMapper);
        memberRepository = new JpaMemberRepositoryAdapter(memberJpaRepository, memberMapper);

        reservationJpaRepository.deleteAll();
        reservationJpaRepository.flush();

        loanJpaRepository.deleteAll();
        loanJpaRepository.flush();

        bookCopyJpaRepository.deleteAll();
        bookCopyJpaRepository.flush();

        memberJpaRepository.deleteAll();
        memberJpaRepository.flush();

        bookJpaRepository.deleteAll();
        bookJpaRepository.flush();

        clock = Clock.fixed(
                Instant.parse("2026-08-28T10:00:00Z"),
                ZoneOffset.UTC
        );
    }

    @Test
    void shouldSaveAndFindReservation()
    {
        Book book = new Book("9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018);

        bookRepository.save(book);

        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD);

        memberRepository.save(member);

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.of(2026,8,24),
                clock
        );

        reservationRepository.save(reservation);

        Optional<Reservation> result = reservationRepository.findById(reservation.getId());

        assertTrue(result.isPresent());

        Reservation loadedReservation = result.get();

        assertEquals(reservation.getId(), loadedReservation.getId());

        assertEquals(member.getId(), loadedReservation.getMember().getId());
        assertEquals(member.getName(), loadedReservation.getMember().getName());
        assertEquals(member.getEmail(), loadedReservation.getMember().getEmail());
        assertEquals(MemberType.STANDARD, loadedReservation.getMember().getType());

        assertEquals(book.getIsbn(), loadedReservation.getBook().getIsbn());
        assertEquals(book.getTitle(), loadedReservation.getBook().getTitle());
        assertEquals(book.getAuthor(), loadedReservation.getBook().getAuthor());
        assertEquals(book.getPublicationYear(), loadedReservation.getBook().getPublicationYear());

        assertEquals(reservation.getId(), loadedReservation.getId());
        assertEquals(reservation.getReservedAt(), loadedReservation.getReservedAt());
        assertEquals(reservation.getStatus(), loadedReservation.getStatus());
        assertEquals(reservation.getCancelledAt(), loadedReservation.getCancelledAt());

    }

    @Test
    void shouldSaveAndFindAllReservations()
    {
        Book book = new Book("9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018);

        bookRepository.save(book);

        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD);

        memberRepository.save(member);

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.of(2026,8,24),
                clock
        );
        reservationRepository.save(reservation);

        Book book1 = new Book(
                "978-2070360024",
                "L'Étranger",
                "Albert Camus",
                1942
        );
        bookRepository.save(book1);

        Member member1 = new Member(
                "Jane Smith",
                "jane@example.com",
                MemberType.STANDARD
        );
        memberRepository.save(member1);

        Reservation reservation1 = new Reservation(
                member1,
                book1,
                LocalDate.of(2026,8,24),
                clock
        );
        reservationRepository.save(reservation1);

        List<Reservation> reservations = reservationRepository.findAll();

        assertEquals(2, reservations.size());
        assertTrue(reservations.contains(reservation));
        assertTrue(reservations.contains(reservation1));
    }

    @Test
    void shouldFindReservationByStatus()
    {
        Book book = new Book("9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018);

        bookRepository.save(book);

        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "john smith",
                "john@example.com",
                MemberType.STANDARD);

        memberRepository.save(member);

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.of(2026,8,24),
                clock
        );
        reservationRepository.save(reservation);

        Book book1 = new Book(
                "978-2070360024",
                "L'Étranger",
                "Albert Camus",
                1942
        );
        bookRepository.save(book1);

        Member member1 = new Member(
                "Jane Smith",
                "jane@example.com",
                MemberType.STANDARD
        );
        memberRepository.save(member1);

        Reservation reservation1 = new Reservation(
                member1,
                book1,
                LocalDate.of(2026,8,24),
                clock
        );
        reservationRepository.save(reservation1);

        List<Reservation> activeReservations = reservationRepository.findAllByStatus(ReservationStatus.ACTIVE);
        assertEquals(2, activeReservations.size());
        assertTrue(activeReservations.contains(reservation));
        assertTrue(activeReservations.contains(reservation1));

        reservation.cancel();
        reservationRepository.save(reservation);

        List<Reservation> cancelledReservations = reservationRepository.findAllByStatus(ReservationStatus.CANCELLED);
        assertEquals(1, cancelledReservations.size());
        assertTrue(cancelledReservations.contains(reservation));
        assertEquals(reservation.getCancelledAt(),
                cancelledReservations.get(0).getCancelledAt());
    }

    @Test
    void shouldFindReservationByBookIsbn()
    {
        Book book = new Book(
                "978-2070360024",
                "L'Étranger",
                "Albert Camus",
                1942
        );
        bookRepository.save(book);

        Member member = new Member(
                "Jane Smith",
                "jane@example.com",
                MemberType.STANDARD
        );
        memberRepository.save(member);

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.of(2026,8,24),
                clock
        );
        reservationRepository.save(reservation);

        List<Reservation> result = reservationRepository.findByBookIsbn(book.getIsbn());

        assertEquals(book.getIsbn(), result.get(0).getBook().getIsbn());
        assertEquals(book.getAuthor(), result.get(0).getBook().getAuthor());
        assertEquals(book.getPublicationYear(), result.get(0).getBook().getPublicationYear());
        assertEquals(book.getTitle(), result.get(0).getBook().getTitle());
    }

    @Test
    void shouldFindReservationByMemberId()
    {
        Book book = new Book(
                "978-2070360024",
                "L'Étranger",
                "Albert Camus",
                1942
        );
        bookRepository.save(book);

        Member member = new Member(
                "Jane Smith",
                "jane@example.com",
                MemberType.STANDARD
        );
        memberRepository.save(member);

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.of(2026,8,24),
                clock
        );
        reservationRepository.save(reservation);

        List<Reservation> result = reservationRepository.findByMemberId(member.getId());

        assertEquals(member.getId(), result.get(0).getMember().getId());
        assertEquals(member.getName(), result.get(0).getMember().getName());
        assertEquals(member.getEmail(), result.get(0).getMember().getEmail());
        assertEquals(MemberType.STANDARD, result.get(0).getMember().getType());
    }

}
