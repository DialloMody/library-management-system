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
}

