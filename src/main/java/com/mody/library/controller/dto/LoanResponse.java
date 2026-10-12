package com.mody.library.controller.dto;

import com.mody.library.enums.LoanStatus;

import java.time.LocalDate;
import java.util.UUID;

public record LoanResponse(
        UUID id,
        UUID memberId,
        UUID bookCopyId,
        String isbn,
        LocalDate borrowedAt,
        LocalDate dueDate,
        LocalDate returnedAt,
        LoanStatus status
) {}
