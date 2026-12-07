package org.example.ticketreservator.reservation;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findAllByOrderByIdDesc();

    List<Reservation> findByUserIdOrderByIdDesc(long userId);

    List<Reservation> findByStatusAndPaymentDeadlineBefore(ReservationStatus status, LocalDateTime moment);
}
