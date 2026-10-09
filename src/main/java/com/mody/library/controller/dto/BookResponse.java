package com.mody.library.controller.dto;

public record BookResponse(
        String isbn,
        String title,
        String author,
        int publicationYear
){}
