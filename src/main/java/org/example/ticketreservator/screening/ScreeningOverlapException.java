package org.example.ticketreservator.screening;

import org.example.ticketreservator.common.exception.ResourceConflictException;

class ScreeningOverlapException extends ResourceConflictException {

    ScreeningOverlapException(long hallId) {
        super("Another screening is scheduled in hall " + hallId + " during this time");
    }
}
