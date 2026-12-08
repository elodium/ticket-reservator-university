package org.example.ticketreservator.reservation.payment;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SimulatedPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(SimulatedPaymentGateway.class);

    @Override
    public void charge(PaymentRequest paymentRequest, BigDecimal amount) {
        String cardNumber = paymentRequest.cardNumber();
        log.info("Simulated payment of {} accepted for card ending with {}",
                amount, cardNumber.substring(cardNumber.length() - 4));
    }
}
