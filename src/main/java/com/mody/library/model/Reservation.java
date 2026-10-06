package com.mody.library.model;

import com.mody.library.enums.ReservationStatus;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class Reservation
{
    private final UUID id;
    private final Member member;
    private final Book book;
    private final LocalDate reservedAt;
    private ReservationStatus status;
    private LocalDate cancelledAt;
    private final Clock clock;

    public Reservation(
            Member member,
            Book book,
            LocalDate reservedAt,
            Clock clock)
    {
        this.id = UUID.randomUUID();

        this.member = Objects.requireNonNull(
                member,
                "Member cannot be null."
        );

        this.book = Objects.requireNonNull(
                book,
                "Book cannot be null."
        );

        this.reservedAt = Objects.requireNonNull(
                reservedAt,
                "Reserved date cannot be null."
        );

        this.clock = Objects.requireNonNull(
                clock,
                "Clock cannot be null."
        );

        this.status = ReservationStatus.ACTIVE;
        this.cancelledAt = null;
    }

    private  Reservation(UUID id, Member member, Book book, LocalDate reservedAt,
                         ReservationStatus status, LocalDate cancelledAt, Clock clock)
    {
        this.id = Objects.requireNonNull(id, "Reservation id cannot be null.");
        this.member = Objects.requireNonNull(member, "Member cannot be null.");
        this.book = Objects.requireNonNull(book, "Book cannot be null.");
        this.reservedAt = Objects.requireNonNull(reservedAt, "Reserved date cannot be null.");
        this.status = Objects.requireNonNull(status, "Reservation status cannot be null.");
        this.cancelledAt = cancelledAt;
        this.clock = Objects.requireNonNull(clock, "Clock cannot be null.");

    }

    public void cancel()
    {
        if (status != ReservationStatus.ACTIVE)
        {
            throw new IllegalStateException("Reservation can't be cancelled when its status is " + status + ".");
        }
        cancelledAt = LocalDate.now(clock);
        this.status = ReservationStatus.CANCELLED;
    }

    public void fulfill()
    {
        if (status != ReservationStatus.ACTIVE)
        {
            throw new IllegalStateException("Reservation cannot be fulfilled when its status is " + status + ".");
        }
        this.status = ReservationStatus.FULFILLED;
    }

    @Override
    public boolean equals(Object o)
    {
        if (!(o instanceof Reservation that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode()
    {
        return Objects.hashCode(id);
    }

    public UUID getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public Book getBook() {
        return book;
    }

    public LocalDate getReservedAt() {
        return reservedAt;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public LocalDate getCancelledAt()
    {
        return cancelledAt;
    }

    public static Reservation reconstruct(
            UUID id,
            Member member,
            Book book,
            LocalDate reservedAt,
            ReservationStatus status,
            LocalDate cancelledAt,
            Clock clock)
    {
        return new Reservation(
                id,
                member,
                book,
                reservedAt,
                status,
                cancelledAt,
                clock
        );
    }
}

