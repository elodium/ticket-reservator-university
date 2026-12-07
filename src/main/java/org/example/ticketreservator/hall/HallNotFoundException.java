package org.example.ticketreservator.hall;

import org.example.ticketreservator.common.exception.ResourceNotFoundException;

class HallNotFoundException extends ResourceNotFoundException {

    HallNotFoundException(long id) {
        super("Hall " + id + " does not exist");
    }
}
