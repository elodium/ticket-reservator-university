package org.example.ticketreservator.screening;

import org.example.ticketreservator.common.exception.ResourceNotFoundException;

class ScreeningNotFoundException extends ResourceNotFoundException {

    ScreeningNotFoundException(long id) {
        super("Screening " + id + " does not exist");
    }
}
