package org.example.ticketreservator.film;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/films")
public class FilmController {

    private final FilmService filmService;

    public FilmController(FilmService filmService) {
        this.filmService = filmService;
    }

    @GetMapping
    public List<FilmResponse> findAll() {
        return filmService.findAll();
    }

    @GetMapping("/{id}")
    public FilmResponse findById(@PathVariable long id) {
        return filmService.findById(id);
    }

    @PostMapping
    public ResponseEntity<FilmResponse> create(@Valid @RequestBody FilmRequest request) {
        FilmResponse film = filmService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment(film.id().toString())
                .build()
                .toUri();
        return ResponseEntity.created(location).body(film);
    }

    @PutMapping("/{id}")
    public FilmResponse update(@PathVariable long id, @Valid @RequestBody FilmRequest request) {
        return filmService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        filmService.delete(id);
    }
}
