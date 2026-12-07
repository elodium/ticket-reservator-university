package org.example.ticketreservator.reservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.example.ticketreservator.screening.CinemaTimeConverter;
import org.example.ticketreservator.screening.Screening;
import org.example.ticketreservator.seat.Seat;
import org.example.ticketreservator.user.User;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "screening_id")
    private Screening screening;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    @Column(name = "total_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Convert(converter = CinemaTimeConverter.class)
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Convert(converter = CinemaTimeConverter.class)
    @Column(name = "payment_deadline", nullable = false)
    private LocalDateTime paymentDeadline;

    @Convert(converter = CinemaTimeConverter.class)
    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL)
    private List<ReservationSeat> seats = new ArrayList<>();

    protected Reservation() {
    }

    Reservation(User user, Screening screening, LocalDateTime createdAt, LocalDateTime paymentDeadline) {
        this.user = user;
        this.screening = screening;
        this.createdAt = createdAt;
        this.paymentDeadline = paymentDeadline;
        this.status = ReservationStatus.PENDING;
        this.totalPrice = BigDecimal.ZERO;
    }

    void addSeat(Seat seat, BigDecimal price) {
        seats.add(new ReservationSeat(this, seat, screening, price));
        totalPrice = totalPrice.add(price);
    }

    boolean isOwnedBy(User candidate) {
        return user.getId().equals(candidate.getId());
    }

    boolean isPaymentOverdue(LocalDateTime now) {
        return status == ReservationStatus.PENDING && now.isAfter(paymentDeadline);
    }

    void confirm(LocalDateTime paidAt) {
        changeStatus(ReservationStatus.CONFIRMED);
        confirmedAt = paidAt;
    }

    void cancel() {
        changeStatus(ReservationStatus.CANCELLED);
        seats.forEach(ReservationSeat::release);
    }

    void expire() {
        changeStatus(ReservationStatus.EXPIRED);
        seats.forEach(ReservationSeat::release);
    }

    private void changeStatus(ReservationStatus newStatus) {
        if (!status.canChangeTo(newStatus)) {
            throw new InvalidReservationStatusChangeException(id, status, newStatus);
        }
        status = newStatus;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Screening getScreening() {
        return screening;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getPaymentDeadline() {
        return paymentDeadline;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public List<ReservationSeat> getSeats() {
        return List.copyOf(seats);
    }
}
