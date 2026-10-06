package com.mody.library.persistence.entity;

import com.mody.library.enums.ReservationStatus;
import jakarta.persistence.*;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "reservations")
public class ReservationEntity
{
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "member_id", nullable = false)
    private MemberEntity member;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_id", nullable = false)
    private BookEntity book;

    private LocalDate reservedAt;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    private LocalDate cancelledAt;

    public ReservationEntity() {}

    public ReservationEntity(
            UUID id,
            MemberEntity member,
            BookEntity book,
            LocalDate reservedAt,
            ReservationStatus status,
            LocalDate cancelledAt)
    {
        this.id = id;
        this.member = member;
        this.book = book;
        this.reservedAt = reservedAt;
        this.status = status;
        this.cancelledAt = cancelledAt;
    }

    public UUID getId()
    {
        return id;
    }

    public MemberEntity getMember() {
        return member;
    }

    public BookEntity getBook() {
        return book;
    }

    public LocalDate getReservedAt() {
        return reservedAt;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public LocalDate getCancelledAt() {
        return cancelledAt;
    }
}
