package org.example.ticketreservator.reservation.pricing;

import java.math.BigDecimal;
import java.util.Map;

import org.example.ticketreservator.screening.ScreeningTechnology;
import org.example.ticketreservator.seat.SeatType;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.pricing")
public record PricingProperties(
        Map<SeatType, BigDecimal> seatTypeMultipliers,
        Map<ScreeningTechnology, BigDecimal> technologyMultipliers
) {

    public PricingProperties {
        requireMultiplierForEach(SeatType.values(), seatTypeMultipliers, "seat-type-multipliers");
        requireMultiplierForEach(ScreeningTechnology.values(), technologyMultipliers, "technology-multipliers");
    }

    BigDecimal multiplierFor(SeatType seatType) {
        return seatTypeMultipliers.get(seatType);
    }

    BigDecimal multiplierFor(ScreeningTechnology technology) {
        return technologyMultipliers.get(technology);
    }

    private static <E extends Enum<E>> void requireMultiplierForEach(
            E[] values, Map<E, BigDecimal> multipliers, String propertyName) {
        for (E value : values) {
            if (multipliers == null || multipliers.get(value) == null) {
                throw new IllegalStateException("Missing property app.pricing." + propertyName + "." + value);
            }
        }
    }
}
