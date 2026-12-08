package org.example.ticketreservator.files;

import jakarta.validation.Validator;
import org.example.ticketreservator.common.exception.ResourceConflictException;
import org.example.ticketreservator.hall.HallRequest;
import org.example.ticketreservator.hall.HallService;
import org.example.ticketreservator.seat.SeatService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class HallImportService {
    private final HallService halls;
    private final SeatService seats;
    private final Validator validator;

    HallImportService(HallService halls, SeatService seats, Validator validator) {
        this.halls = halls;
        this.seats = seats;
        this.validator = validator;
    }

    record Result(int hallsCreated, int seatsCreated) {}

    @Transactional
    public Result create(HallFile file) {
        if (file == null || file.halls() == null) {
            throw invalid("Expected a halls list");
        }
        int seatCount = 0;
        for (int i = 0; i < file.halls().size(); i++) {
            var hall = file.halls().get(i);
            String location = "halls[" + i + "]";
            if (hall == null || hall.seats == null) {
                throw invalid(location + " must contain a name and a seats list");
            }
            var request = new HallRequest(hall.name);
            validate(request, location);
            long id = halls.create(request).id();
            for (int j = 0; j < hall.seats.size(); j++) {
                var seat = hall.seats.get(j);
                validate(seat, location + ".seats[" + j + "]");
                try {
                    seats.create(id, seat);
                } catch (ResourceConflictException ex) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate seat in hall " + hall.name
                            + " at row " + seat.row() + ", number " + seat.number(), ex);
                }
                seatCount++;
            }
        }
        return new Result(file.halls().size(), seatCount);
    }

    private void validate(Object value, String location) {
        if (value == null) {
            throw invalid(location + " must not be null");
        }
        for (var violation : validator.validate(value)) {
            throw invalid(location + "." + violation.getPropertyPath() + " " + violation.getMessage());
        }
    }

    private static ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
