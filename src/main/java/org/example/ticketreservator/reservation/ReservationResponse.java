package org.example.ticketreservator.reservation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record ReservationResponse(
        Long id,
        Long userId,
        String userEmail,
        Long screeningId,
        ReservationStatus status,
        BigDecimal totalPrice,
        LocalDateTime createdAt,
        LocalDateTime paymentDeadline,
        LocalDateTime confirmedAt,
        List<ReservedSeatResponse> seats
) {

    static ReservationResponse from(Reservation reservation) {
        List<ReservedSeatResponse> seats = reservation.getSeats().stream()
                .map(ReservedSeatResponse::from)
                .sorted(Comparator.comparingInt(ReservedSeatResponse::row)
                        .thenComparingInt(ReservedSeatResponse::number))
                .toList();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getUser().getId(),
                reservation.getUser().getEmail(),
                reservation.getScreening().getId(),
                reservation.getStatus(),
                reservation.getTotalPrice().setScale(2, RoundingMode.HALF_UP),
                reservation.getCreatedAt(),
                reservation.getPaymentDeadline(),
                reservation.getConfirmedAt(),
                seats
        );
    }
}
