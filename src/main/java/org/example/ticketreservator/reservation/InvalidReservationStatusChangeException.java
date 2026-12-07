package org.example.ticketreservator.reservation;

import org.example.ticketreservator.common.exception.ResourceConflictException;

class InvalidReservationStatusChangeException extends ResourceConflictException {

    InvalidReservationStatusChangeException(Long id, ReservationStatus currentStatus, ReservationStatus newStatus) {
        super("Reservation " + id + " cannot change status from " + currentStatus + " to " + newStatus);
    }
}
