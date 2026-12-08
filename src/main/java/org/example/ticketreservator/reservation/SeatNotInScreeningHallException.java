package org.example.ticketreservator.reservation;

import org.example.ticketreservator.common.exception.InvalidRequestException;

class SeatNotInScreeningHallException extends InvalidRequestException {

    SeatNotInScreeningHallException(long seatId, long screeningId) {
        super("Seat " + seatId + " does not belong to the hall of screening " + screeningId);
    }
}
