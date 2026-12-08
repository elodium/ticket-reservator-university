package org.example.ticketreservator.reservation;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.example.ticketreservator.reservation.payment.PaymentRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<ReservationResponse> findAll() {
        return reservationService.findAll();
    }

    @GetMapping("/{id}")
    public ReservationResponse findById(@PathVariable long id) {
        return reservationService.findById(id);
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse reservation = reservationService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment(reservation.id().toString())
                .build()
                .toUri();
        return ResponseEntity.created(location).body(reservation);
    }

    @PostMapping("/{id}/payment")
    public ReservationResponse pay(@PathVariable long id, @Valid @RequestBody PaymentRequest paymentRequest) {
        return reservationService.pay(id, paymentRequest);
    }

    @PostMapping("/{id}/cancel")
    public ReservationResponse cancel(@PathVariable long id) {
        return reservationService.cancel(id);
    }
}
