package org.example.ticketreservator.film;

public record FilmResponse(Long id, String title, String description, int durationMinutes, String genre) {
}
