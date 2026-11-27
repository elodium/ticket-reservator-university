package org.example.ticketreservator.film;

class FilmNotFoundException extends RuntimeException {

    FilmNotFoundException(long id) {
        super("Film " + id + " does not exist");
    }
}
