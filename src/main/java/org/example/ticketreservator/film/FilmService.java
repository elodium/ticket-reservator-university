package org.example.ticketreservator.film;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.example.ticketreservator.screening.ScheduledResourceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class FilmService {

    private final FilmRepository filmRepository;

    public FilmService(FilmRepository filmRepository) {
        this.filmRepository = filmRepository;
    }

    public List<FilmResponse> findAll() {
        return filmRepository.findAll(Sort.by("id")).stream()
                .map(FilmService::toResponse)
                .toList();
    }

    public FilmResponse findById(long id) {
        return toResponse(findFilmOrThrow(id));
    }

    @Transactional
    public FilmResponse create(FilmRequest request) {
        Film film = new Film(request.title(), request.description(), request.durationMinutes(), request.genre());
        return toResponse(filmRepository.save(film));
    }

    @Transactional
    public FilmResponse update(long id, FilmRequest request) {
        Film film = findFilmOrThrow(id);
        // Hibernate automatically saves changes to the Film when the transaction commits
        film.update(request.title(), request.description(), request.durationMinutes(), request.genre());
        return toResponse(film);
    }

    @Transactional
    public void delete(long id) {
        if (filmRepository.hasScreenings(id)) {
            throw new ScheduledResourceException("Film", id);
        }
        filmRepository.delete(findFilmOrThrow(id));
    }

    private static FilmResponse toResponse(Film film) {
        return new FilmResponse(film.getId(), film.getTitle(), film.getDescription(),
                film.getDurationMinutes(), film.getGenre());
    }

    public Film findFilmOrThrow(long id) {
        return filmRepository.findById(id).orElseThrow(() -> new FilmNotFoundException(id));
    }
}
