package org.example.ticketreservator.reservation;

import java.time.Clock;

import org.example.ticketreservator.reservation.pricing.PricingProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@EnableConfigurationProperties({ReservationProperties.class, PricingProperties.class})
public class ReservationConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
