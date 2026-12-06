package org.example.ticketreservator.auth;

import org.example.ticketreservator.common.exception.ResourceConflictException;

class EmailAlreadyRegisteredException extends ResourceConflictException {

    EmailAlreadyRegisteredException(String email) {
        super("Email " + email + " is already registered");
    }
}
