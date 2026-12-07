package org.example.ticketreservator.reservation.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.example.ticketreservator.screening.Screening;
import org.example.ticketreservator.seat.Seat;
import org.springframework.stereotype.Component;

@Component
public class MultiplierSeatPriceCalculator implements SeatPriceCalculator {

    private final PricingProperties pricingProperties;

    public MultiplierSeatPriceCalculator(PricingProperties pricingProperties) {
        this.pricingProperties = pricingProperties;
    }

    @Override
    public BigDecimal calculatePrice(Screening screening, Seat seat) {
        return screening.getBasePrice()
                .multiply(pricingProperties.multiplierFor(seat.getType()))
                .multiply(pricingProperties.multiplierFor(screening.getTechnology()))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
