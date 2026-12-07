package org.example.ticketreservator.reservation.pricing;

import java.math.BigDecimal;

import org.example.ticketreservator.screening.Screening;
import org.example.ticketreservator.seat.Seat;

public interface SeatPriceCalculator {

    BigDecimal calculatePrice(Screening screening, Seat seat);
}
