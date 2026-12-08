package org.example.ticketreservator.reservation;

public enum ReservationStatus {
    PENDING,
    CONFIRMED,
    CANCELLED,
    EXPIRED;

    boolean canChangeTo(ReservationStatus newStatus) {
        return switch (this) {
            case PENDING -> newStatus == CONFIRMED || newStatus == CANCELLED || newStatus == EXPIRED;
            case CONFIRMED -> newStatus == CANCELLED;
            case CANCELLED, EXPIRED -> false;
        };
    }
}
