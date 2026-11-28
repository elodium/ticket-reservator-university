package org.example.ticketreservator.film;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class FilmService {

    private final FilmRepository repository;

    public FilmService(FilmRepository repository) {
        this.repository = repository;
    }

    public List<FilmResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream()
                .map(FilmService::toResponse)
                .toList();
    }

    public FilmResponse findById(long id) {
        return toResponse(getFilm(id));
    }

    @Transactional
    public FilmResponse create(FilmRequest request) {
        Film film = new Film(request.title(), request.description(), request.durationMinutes(), request.genre());
        return toResponse(repository.save(film));
    }

    @Transactional
    public FilmResponse update(long id, FilmRequest request) {
        Film film = getFilm(id);
        // Hibernate automatically saves changes to the Film when the transaction commits
        film.update(request.title(), request.description(), request.durationMinutes(), request.genre());
        return toResponse(film);
    }

    @Transactional
    public void delete(long id) {
        repository.delete(getFilm(id));
    }

    private static FilmResponse toResponse(Film film) {
        return new FilmResponse(film.getId(), film.getTitle(), film.getDescription(),
                film.getDurationMinutes(), film.getGenre());
    }

    private Film getFilm(long id) {
        return repository.findById(id).orElseThrow(() -> new FilmNotFoundException(id));
    }
}
