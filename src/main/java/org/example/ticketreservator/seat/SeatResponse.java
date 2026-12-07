package org.example.ticketreservator.seat;

public record SeatResponse(Long id, Long hallId, int row, int number, SeatType type) {

    static SeatResponse from(Seat seat) {
        return new SeatResponse(seat.getId(), seat.getHall().getId(), seat.getRow(), seat.getNumber(), seat.getType());
    }
}
