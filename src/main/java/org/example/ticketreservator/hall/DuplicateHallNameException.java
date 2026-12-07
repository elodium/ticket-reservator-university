package org.example.ticketreservator.hall;

import org.example.ticketreservator.common.exception.ResourceConflictException;

class DuplicateHallNameException extends ResourceConflictException {

    DuplicateHallNameException(String name) {
        super("A hall named " + name + " already exists");
    }
}
