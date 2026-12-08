package org.example.ticketreservator.screening;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ScreeningRepository extends JpaRepository<Screening, Long> {

    default List<Screening> list(Long filmId, LocalDate date) {
        var from = date == null ? null : date.atStartOfDay();
        return list(filmId, from, from == null ? null : from.plusDays(1));
    }

    @Query("""
            select s from Screening s join fetch s.film join fetch s.hall
            where (:filmId is null or s.film.id = :filmId)
              and (:fromTime is null or s.startTime >= :fromTime)
              and (:untilTime is null or s.startTime < :untilTime)
            order by s.startTime, s.id
            """)
    List<Screening> list(Long filmId, LocalDateTime fromTime, LocalDateTime untilTime);

    // In a deferred SQLite transaction the first write acquires the writer lock.
    // Acquire it before reading the schedule, without modifying an existing screening.
    @Modifying
    @Query(value = "UPDATE screenings SET id = id WHERE 0", nativeQuery = true)
    void lockScheduleForWrite();

    @Query("""
            select count(s) > 0 from Screening s
            where s.hall.id = :hallId and (:excludedId is null or s.id <> :excludedId)
              and s.startTime < :endTime and s.endTime > :startTime
            """)
    boolean overlaps(long hallId, Long excludedId, LocalDateTime startTime, LocalDateTime endTime);
}
