package org.example.ticketreservator.reservation;

import java.math.BigDecimal;

import org.example.ticketreservator.seat.SeatType;

public record SeatAvailabilityResponse(
        Long seatId,
        int row,
        int number,
        SeatType type,
        BigDecimal price,
        boolean available
) {
}
