package com.mody.library.controller.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record UpdateBookRequest(
        @NotBlank(message = "Title  is required.")
        String title,

        @NotBlank(message = "Author is required.")
        String author,

        @Min(value = 1, message = "Publication year must be positive.")
        int publicationYear
) {
}
