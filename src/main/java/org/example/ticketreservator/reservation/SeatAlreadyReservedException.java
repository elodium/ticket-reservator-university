package org.example.ticketreservator.reservation;

import java.util.Collection;

import org.example.ticketreservator.common.exception.ResourceConflictException;

class SeatAlreadyReservedException extends ResourceConflictException {

    SeatAlreadyReservedException(long screeningId, Collection<Long> seatIds) {
        super("Seats " + seatIds + " are already reserved for screening " + screeningId);
    }

    SeatAlreadyReservedException(long screeningId) {
        super("Some of the selected seats are already reserved for screening " + screeningId);
    }
}
