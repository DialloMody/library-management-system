package com.mody.library.controller.dto;

import java.util.UUID;

public record BorrowBookRequest(
        UUID memberId,
        String isbn
) {}
