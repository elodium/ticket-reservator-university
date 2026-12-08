package org.example.ticketreservator.reservation;

import org.example.ticketreservator.common.exception.ResourceAccessDeniedException;

class ReservationAccessDeniedException extends ResourceAccessDeniedException {

    ReservationAccessDeniedException(long id) {
        super("You do not have access to reservation " + id);
    }
}
