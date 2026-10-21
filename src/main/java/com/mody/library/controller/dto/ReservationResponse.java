package com.mody.library.controller.dto;

import com.mody.library.enums.ReservationStatus;

import java.time.LocalDate;
import java.util.UUID;

public record ReservationResponse(
        UUID id,
        UUID memberId,
        String isbn,
        LocalDate reservedAt,
        ReservationStatus status,
        LocalDate cancelledAt
)
{}
