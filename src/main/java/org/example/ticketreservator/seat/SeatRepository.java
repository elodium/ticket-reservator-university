package org.example.ticketreservator.seat;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByHallIdOrderByRowAscNumberAsc(long hallId);

    @Modifying
    @Query("""
            delete from Seat s where s.id = :id
              and not exists (select rs.id from ReservationSeat rs where rs.seat = s)
            """)
    int deleteIfUnreserved(long id);
}
