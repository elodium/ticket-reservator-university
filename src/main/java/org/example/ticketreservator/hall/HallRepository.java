package org.example.ticketreservator.hall;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface HallRepository extends JpaRepository<Hall, Long> {

    @Query("select count(s) > 0 from Screening s where s.hall.id = :id")
    boolean hasScreenings(long id);
}
