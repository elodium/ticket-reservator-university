package org.example.ticketreservator.seat;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SeatRequest(@Positive int row, @Positive int number, @NotNull SeatType type) {
}
