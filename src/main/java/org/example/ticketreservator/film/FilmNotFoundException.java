package org.example.ticketreservator.film;

import org.example.ticketreservator.common.exception.ResourceNotFoundException;

class FilmNotFoundException extends ResourceNotFoundException {

    FilmNotFoundException(long id) {
        super("Film " + id + " does not exist");
    }
}
