package org.example.ticketreservator.reservation;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ReservationSeatRepository extends JpaRepository<ReservationSeat, Long> {

    @Query("""
            select rs.seat.id from ReservationSeat rs
            where rs.screening.id = :screeningId and rs.active = true and rs.seat.id in :seatIds
            """)
    List<Long> findReservedSeatIds(long screeningId, Collection<Long> seatIds);

    @Query("""
            select rs.seat.id from ReservationSeat rs
            where rs.screening.id = :screeningId and rs.active = true
            """)
    List<Long> findReservedSeatIds(long screeningId);
}
