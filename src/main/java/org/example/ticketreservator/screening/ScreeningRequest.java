package org.example.ticketreservator.screening;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ScreeningRequest(
        @NotNull @Positive Long filmId,
        @NotNull @Positive Long hallId,
        @NotNull LocalDateTime startTime,
        @NotNull ScreeningTechnology technology,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal basePrice
) {
}
