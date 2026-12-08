package org.example.ticketreservator.seat;

import java.sql.SQLException;
import java.util.List;

import org.example.ticketreservator.hall.HallService;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SeatService {

    private final SeatRepository seats;
    private final HallService halls;

    public SeatService(SeatRepository seats, HallService halls) {
        this.seats = seats;
        this.halls = halls;
    }

    public List<SeatResponse> list(long hallId) {
        return getHallSeats(hallId).stream().map(SeatResponse::from).toList();
    }

    public List<Seat> getHallSeats(long hallId) {
        halls.getHall(hallId);
        return seats.findByHallIdOrderByRowAscNumberAsc(hallId);
    }

    @Transactional
    public SeatResponse create(long hallId, SeatRequest request) {
        return save(new Seat(halls.getHall(hallId), request));
    }

    @Transactional
    public SeatResponse update(long id, SeatRequest request) {
        Seat seat = getSeat(id);
        seat.update(request);
        return save(seat);
    }

    @Transactional
    public void delete(long id) {
        if (seats.deleteIfUnreserved(id) == 0) {
            if (seats.existsById(id)) {
                throw new SeatHasReservationsException(id);
            }
            throw new SeatNotFoundException(id);
        }
    }

    public Seat getSeat(long id) {
        return seats.findById(id).orElseThrow(() -> new SeatNotFoundException(id));
    }

    private SeatResponse save(Seat seat) {
        try {
            return SeatResponse.from(seats.saveAndFlush(seat));
        } catch (DataAccessException ex) {
            Throwable cause = ex.getMostSpecificCause();
            if (cause instanceof SQLException && String.valueOf(cause.getMessage())
                    .contains("UNIQUE constraint failed: seats.hall_id, seats.row_number, seats.seat_number")) {
                throw new DuplicateSeatException(seat);
            }
            throw ex;
        }
    }
}
