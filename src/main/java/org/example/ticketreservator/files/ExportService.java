package org.example.ticketreservator.files;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import org.example.ticketreservator.hall.HallRepository;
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

    ExportService(HallRepository halls, SeatRepository seats) {
        this.halls = halls;
        this.seats = seats;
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
}
