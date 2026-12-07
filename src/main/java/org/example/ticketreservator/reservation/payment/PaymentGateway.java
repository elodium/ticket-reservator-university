package org.example.ticketreservator.reservation.payment;

import java.math.BigDecimal;

public interface PaymentGateway {

    void charge(PaymentRequest paymentRequest, BigDecimal amount);
}
