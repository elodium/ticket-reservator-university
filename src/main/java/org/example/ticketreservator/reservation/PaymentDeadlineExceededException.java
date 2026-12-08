package org.example.ticketreservator.reservation;

import org.example.ticketreservator.common.exception.ResourceConflictException;

class PaymentDeadlineExceededException extends ResourceConflictException {

    PaymentDeadlineExceededException(long id) {
        super("Payment deadline for reservation " + id + " has passed");
    }
}
