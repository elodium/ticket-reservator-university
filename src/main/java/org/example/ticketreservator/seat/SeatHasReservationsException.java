package org.example.ticketreservator.seat;

import org.example.ticketreservator.common.exception.ResourceConflictException;

class SeatHasReservationsException extends ResourceConflictException {

    SeatHasReservationsException(long id) {
        super("Seat " + id + " has reservations and cannot be deleted");
    }
}
