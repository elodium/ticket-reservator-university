package org.example.ticketreservator.reservation;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SeatAvailabilityController {

    private final SeatAvailabilityService seatAvailabilityService;

    public SeatAvailabilityController(SeatAvailabilityService seatAvailabilityService) {
        this.seatAvailabilityService = seatAvailabilityService;
    }

    @GetMapping("/api/screenings/{screeningId}/seats")
    public List<SeatAvailabilityResponse> findSeatAvailability(@PathVariable long screeningId) {
        return seatAvailabilityService.findSeatAvailability(screeningId);
    }
}
