package org.example.ticketreservator.reservation.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PaymentRequest(
        @NotBlank String cardHolder,
        @NotBlank @Pattern(regexp = "\\d{16}") String cardNumber,
        @NotBlank @Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}") String expiryDate,
        @NotBlank @Pattern(regexp = "\\d{3}") String cvv
) {
}
