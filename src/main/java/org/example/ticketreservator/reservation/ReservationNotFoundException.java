package org.example.ticketreservator.reservation;

import org.example.ticketreservator.common.exception.ResourceNotFoundException;

class ReservationNotFoundException extends ResourceNotFoundException {

    ReservationNotFoundException(long id) {
        super("Reservation " + id + " does not exist");
    }
}
