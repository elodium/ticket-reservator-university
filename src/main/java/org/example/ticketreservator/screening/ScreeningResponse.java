package org.example.ticketreservator.screening;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ScreeningResponse(Long id, Long filmId, Long hallId, LocalDateTime startTime,
                                LocalDateTime endTime, ScreeningTechnology technology, BigDecimal basePrice) {

    static ScreeningResponse from(Screening s) {
        return new ScreeningResponse(s.getId(), s.getFilm().getId(), s.getHall().getId(),
                s.getStartTime(), s.getEndTime(), s.getTechnology(), s.getBasePrice());
    }
}
