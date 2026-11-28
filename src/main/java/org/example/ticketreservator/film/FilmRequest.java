package org.example.ticketreservator.film;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FilmRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank String description,
        @Positive int durationMinutes,
        @NotBlank @Size(max = 255) String genre
) {
}
