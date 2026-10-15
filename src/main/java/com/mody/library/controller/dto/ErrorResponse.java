package com.mody.library.controller.dto;

public record ErrorResponse(
        int status,
        String error,
        String message
) {}

