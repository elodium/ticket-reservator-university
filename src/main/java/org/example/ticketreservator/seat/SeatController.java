package org.example.ticketreservator.seat;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api")
public class SeatController {

    private final SeatService seats;

    public SeatController(SeatService seats) {
        this.seats = seats;
    }

    @GetMapping("/halls/{hallId}/seats")
    public List<SeatResponse> list(@PathVariable long hallId) {
        return seats.list(hallId);
    }

    @PostMapping("/halls/{hallId}/seats")
    public ResponseEntity<SeatResponse> create(@PathVariable long hallId, @Valid @RequestBody SeatRequest request) {
        SeatResponse seat = seats.create(hallId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/seats/{id}").buildAndExpand(seat.id()).toUri();
        return ResponseEntity.created(location).body(seat);
    }

    @PutMapping("/seats/{id}")
    public SeatResponse update(@PathVariable long id, @Valid @RequestBody SeatRequest request) {
        return seats.update(id, request);
    }

    @DeleteMapping("/seats/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        seats.delete(id);
    }
}
