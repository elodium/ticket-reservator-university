package org.example.ticketreservator.seat;

import org.example.ticketreservator.common.exception.ResourceNotFoundException;

class SeatNotFoundException extends ResourceNotFoundException {

    SeatNotFoundException(long id) {
        super("Seat " + id + " does not exist");
    }
}
