package org.example.ticketreservator.film;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FilmRepository extends JpaRepository<Film, Long> {

    @Query("select count(s) > 0 from Screening s where s.film.id = :id")
    boolean hasScreenings(long id);
}
