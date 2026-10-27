package com.mody.library.controller.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateBookRequest(
        @NotBlank(message = "ISBN is required.")
        String isbn,

        @NotBlank(message = "Title is required.")
        String title,

        @NotBlank(message = "Author is required." )
        String author,

        @Min(value = 1, message = "Publication year must be positive.")
        int publicationYear
){ }
