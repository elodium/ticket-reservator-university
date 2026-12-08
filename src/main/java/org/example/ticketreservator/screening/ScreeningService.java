package org.example.ticketreservator.screening;

import java.time.LocalDate;
import java.util.List;

import org.example.ticketreservator.film.FilmService;
import org.example.ticketreservator.hall.HallService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ScreeningService {

    private final ScreeningRepository screenings;
    private final FilmService films;
    private final HallService halls;

    public ScreeningService(ScreeningRepository screenings, FilmService films, HallService halls) {
        this.screenings = screenings;
        this.films = films;
        this.halls = halls;
    }

    public List<ScreeningResponse> list(Long filmId, LocalDate date) {
        return screenings.list(filmId, date).stream().map(ScreeningResponse::from).toList();
    }

    public ScreeningResponse findById(long id) {
        return ScreeningResponse.from(getScreening(id));
    }

    @Transactional
    public ScreeningResponse create(ScreeningRequest request) {
        screenings.lockScheduleForWrite();
        return schedule(new Screening(), request);
    }

    @Transactional
    public ScreeningResponse update(long id, ScreeningRequest request) {
        screenings.lockScheduleForWrite();
        return schedule(getScreening(id), request);
    }

    private ScreeningResponse schedule(Screening screening, ScreeningRequest request) {
        screening.schedule(films.findFilmOrThrow(request.filmId()), halls.getHall(request.hallId()), request);
        if (screenings.overlaps(request.hallId(), screening.getId(), screening.getStartTime(), screening.getEndTime())) {
            throw new ScreeningOverlapException(request.hallId());
        }
        return ScreeningResponse.from(screenings.save(screening));
    }

    @Transactional
    public void delete(long id) {
        screenings.lockScheduleForWrite();
        Screening screening = getScreening(id);
        if (screenings.hasReservations(id)) {
            throw new ScreeningHasReservationsException(id);
        }
        screenings.delete(screening);
    }

    public Screening getScreening(long id) {
        return screenings.findById(id).orElseThrow(() -> new ScreeningNotFoundException(id));
    }
}
