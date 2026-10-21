package com.mody.library.controller.dto;

import java.util.UUID;

public record ReserveBookRequest(
    UUID memberId,
    String isbn
)
{}