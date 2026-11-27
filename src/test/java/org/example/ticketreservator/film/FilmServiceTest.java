package org.example.ticketreservator.film;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FilmServiceTest {

    private final FilmRepository repository = mock(FilmRepository.class);
    private final FilmService service = new FilmService(repository);

    @Test
    void updatesExistingFilm() {
        Film film = new Film("Arrival", "First contact", 116, "Science fiction");
        when(repository.findById(1L)).thenReturn(Optional.of(film));

        FilmResponse result = service.update(1L, new FilmRequest("Alien", "Distress signal", 117, "Horror"));

        assertThat(result.title()).isEqualTo("Alien");
        assertThat(film.getDescription()).isEqualTo("Distress signal");
        assertThat(film.getDurationMinutes()).isEqualTo(117);
        assertThat(film.getGenre()).isEqualTo("Horror");
    }

    @Test
    void deletesExistingFilm() {
        Film film = new Film("Arrival", "First contact", 116, "Science fiction");
        when(repository.findById(1L)).thenReturn(Optional.of(film));

        service.delete(1L);

        verify(repository).delete(film);
    }

    @Test
    void rejectsUnknownFilmId() {
        assertThatThrownBy(() -> service.findById(42L))
                .isInstanceOf(FilmNotFoundException.class);
    }
}
