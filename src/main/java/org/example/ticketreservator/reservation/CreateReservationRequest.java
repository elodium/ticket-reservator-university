package org.example.ticketreservator.reservation;

import java.util.Set;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateReservationRequest(
        @NotNull @Positive Long screeningId,
        @NotEmpty Set<@NotNull @Positive Long> seatIds
) {
}
