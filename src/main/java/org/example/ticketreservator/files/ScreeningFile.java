package org.example.ticketreservator.files;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.example.ticketreservator.screening.Screening;
import org.example.ticketreservator.screening.ScreeningTechnology;
import com.fasterxml.jackson.annotation.JsonRootName;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonRootName("screenings")
record ScreeningFile(@JacksonXmlElementWrapper(useWrapping = false)
                     @JacksonXmlProperty(localName = "screening") List<Entry> screenings) {

    record Entry(Long id, Long filmId, String filmTitle, Long hallId, String hallName,
                 LocalDateTime startTime, LocalDateTime endTime, ScreeningTechnology technology, BigDecimal basePrice) {
        static Entry from(Screening screening) {
            var film = screening.getFilm();
            var hall = screening.getHall();
            return new Entry(screening.getId(), film.getId(), film.getTitle(), hall.getId(), hall.getName(),
                    screening.getStartTime(), screening.getEndTime(), screening.getTechnology(), screening.getBasePrice());
        }
    }
}
