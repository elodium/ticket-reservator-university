package org.example.ticketreservator.seat;

import org.example.ticketreservator.common.exception.ResourceConflictException;

class DuplicateSeatException extends ResourceConflictException {

    DuplicateSeatException(Seat seat) {
        super("Seat " + seat.getNumber() + " already exists in row " + seat.getRow()
                + " of hall " + seat.getHall().getId());
    }
}
