package org.example.ticketreservator.screening;

import java.net.URI;
import java.time.LocalDate;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/screenings")
public class ScreeningController {

    private final ScreeningService screeningService;

    public ScreeningController(ScreeningService screeningService) {
        this.screeningService = screeningService;
    }

    @GetMapping
    public List<ScreeningResponse> list(@RequestParam(required = false) Long filmId,
                                        @RequestParam(required = false) LocalDate date) {
        return screeningService.list(filmId, date);
    }

    @GetMapping("/{id}")
    public ScreeningResponse findById(@PathVariable long id) {
        return screeningService.findById(id);
    }

    @PostMapping
    public ResponseEntity<ScreeningResponse> create(@Valid @RequestBody ScreeningRequest request) {
        ScreeningResponse screening = screeningService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment(screening.id().toString())
                .build()
                .toUri();
        return ResponseEntity.created(location).body(screening);
    }

    @PutMapping("/{id}")
    public ScreeningResponse update(@PathVariable long id, @Valid @RequestBody ScreeningRequest request) {
        return screeningService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        screeningService.delete(id);
    }
}
