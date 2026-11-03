package com.mody.library.controller.dto;

import com.mody.library.enums.BookCopyStatus;

import java.util.UUID;

public record BookCopyResponse(
        UUID id,
        BookCopyStatus status
) {}
