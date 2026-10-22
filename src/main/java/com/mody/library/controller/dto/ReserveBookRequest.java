package com.mody.library.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ReserveBookRequest(
    @NotNull(message = "Member ID is required.")
    UUID memberId,

    @NotBlank(message = "ISBN is required.")
    String isbn
)
{}