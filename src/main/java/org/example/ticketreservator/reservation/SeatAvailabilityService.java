package org.example.ticketreservator.reservation;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.example.ticketreservator.reservation.pricing.SeatPriceCalculator;
import org.example.ticketreservator.screening.Screening;
import org.example.ticketreservator.screening.ScreeningService;
import org.example.ticketreservator.seat.Seat;
import org.example.ticketreservator.seat.SeatService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SeatAvailabilityService {

    private final ScreeningService screeningService;
    private final SeatService seatService;
    private final ReservationSeatRepository reservationSeatRepository;
    private final SeatPriceCalculator seatPriceCalculator;

    public SeatAvailabilityService(
            ScreeningService screeningService,
            SeatService seatService,
            ReservationSeatRepository reservationSeatRepository,
            SeatPriceCalculator seatPriceCalculator
    ) {
        this.screeningService = screeningService;
        this.seatService = seatService;
        this.reservationSeatRepository = reservationSeatRepository;
        this.seatPriceCalculator = seatPriceCalculator;
    }

    public List<SeatAvailabilityResponse> findSeatAvailability(long screeningId) {
        Screening screening = screeningService.getScreening(screeningId);
        Set<Long> reservedSeatIds = new HashSet<>(reservationSeatRepository.findReservedSeatIds(screeningId));

        return seatService.getHallSeats(screening.getHall().getId()).stream()
                .map(seat -> toResponse(screening, seat, !reservedSeatIds.contains(seat.getId())))
                .toList();
    }

    private SeatAvailabilityResponse toResponse(Screening screening, Seat seat, boolean available) {
        return new SeatAvailabilityResponse(
                seat.getId(),
                seat.getRow(),
                seat.getNumber(),
                seat.getType(),
                seatPriceCalculator.calculatePrice(screening, seat),
                available
        );
    }
}
