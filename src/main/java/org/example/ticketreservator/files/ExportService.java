package org.example.ticketreservator.files;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import org.example.ticketreservator.hall.HallRepository;
import org.example.ticketreservator.screening.ScreeningRepository;
import org.example.ticketreservator.seat.SeatRepository;
import org.example.ticketreservator.seat.SeatRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class ExportService {
    private final HallRepository halls;
    private final SeatRepository seats;
    private final ScreeningRepository screenings;

    ExportService(HallRepository halls, SeatRepository seats, ScreeningRepository screenings) {
        this.halls = halls;
        this.seats = seats;
        this.screenings = screenings;
    }

    public HallFile exportHalls() {
        var entries = new LinkedHashMap<Long, HallFile.HallEntry>();
        for (var hall : halls.findAll(Sort.by("id"))) {
            entries.put(hall.getId(), new HallFile.HallEntry(hall.getName(), new ArrayList<>()));
        }
        for (var seat : seats.findAll(Sort.by("hall.id", "row", "number"))) {
            var entry = entries.get(seat.getHall().getId());
            entry.seats.add(new SeatRequest(seat.getRow(), seat.getNumber(), seat.getType()));
        }
        return new HallFile(List.copyOf(entries.values()));
    }

    public ScreeningFile exportScreenings(Long filmId, LocalDate date) {
        var entries = screenings.list(filmId, date).stream().map(ScreeningFile.Entry::from).toList();
        return new ScreeningFile(entries);
    }
}
