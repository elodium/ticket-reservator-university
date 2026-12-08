package org.example.ticketreservator.reservation;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.example.ticketreservator.seat.Seat;
import org.example.ticketreservator.seat.SeatType;

public record ReservedSeatResponse(Long seatId, int row, int number, SeatType type, BigDecimal price) {

    static ReservedSeatResponse from(ReservationSeat reservationSeat) {
        Seat seat = reservationSeat.getSeat();
        return new ReservedSeatResponse(seat.getId(), seat.getRow(), seat.getNumber(), seat.getType(),
                reservationSeat.getPrice().setScale(2, RoundingMode.HALF_UP));
    }
}
