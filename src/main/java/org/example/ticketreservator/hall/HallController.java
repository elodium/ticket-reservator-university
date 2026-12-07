package org.example.ticketreservator.hall;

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
@RequestMapping("/api/halls")
public class HallController {

    private final HallService hallService;

    public HallController(HallService hallService) {
        this.hallService = hallService;
    }

    @GetMapping
    public List<HallResponse> findAll() {
        return hallService.findAll();
    }

    @GetMapping("/{id}")
    public HallResponse findById(@PathVariable long id) {
        return hallService.findById(id);
    }

    @PostMapping
    public ResponseEntity<HallResponse> create(@Valid @RequestBody HallRequest request) {
        HallResponse hall = hallService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment(hall.id().toString())
                .build()
                .toUri();
        return ResponseEntity.created(location).body(hall);
    }

    @PutMapping("/{id}")
    public HallResponse update(@PathVariable long id, @Valid @RequestBody HallRequest request) {
        return hallService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        hallService.delete(id);
    }
}
