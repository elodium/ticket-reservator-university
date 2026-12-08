package org.example.ticketreservator.screening;

import org.example.ticketreservator.common.exception.ResourceConflictException;

class ScreeningHasReservationsException extends ResourceConflictException {

    ScreeningHasReservationsException(long id) {
        super("Screening " + id + " has reservations and cannot be deleted");
    }
}
