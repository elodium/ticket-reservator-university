package org.example.ticketreservator.reservation;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.reservation")
public record ReservationProperties(Duration paymentTimeout, Duration expirationCheckInterval) {

    public ReservationProperties {
        requirePositive(paymentTimeout, "payment-timeout");
        requirePositive(expirationCheckInterval, "expiration-check-interval");
    }

    private static void requirePositive(Duration duration, String propertyName) {
        if (duration == null || duration.isNegative() || duration.isZero()) {
            throw new IllegalStateException("Property app.reservation." + propertyName + " must be a positive duration");
        }
    }
}
