package org.example.ticketreservator.hall;

import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Sort;
import org.example.ticketreservator.screening.ScheduledResourceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class HallService {

    private final HallRepository halls;

    public HallService(HallRepository halls) {
        this.halls = halls;
    }

    public List<HallResponse> findAll() {
        return halls.findAll(Sort.by("id")).stream().map(HallResponse::from).toList();
    }

    public HallResponse findById(long id) {
        return HallResponse.from(getHall(id));
    }

    @Transactional
    public HallResponse create(HallRequest request) {
        return save(new Hall(request.name().strip()));
    }

    @Transactional
    public HallResponse update(long id, HallRequest request) {
        Hall hall = getHall(id);
        hall.rename(request.name().strip());
        return save(hall);
    }

    @Transactional
    public void delete(long id) {
        if (halls.hasScreenings(id)) {
            throw new ScheduledResourceException("Hall", id);
        }
        halls.delete(getHall(id));
    }

    public Hall getHall(long id) {
        return halls.findById(id).orElseThrow(() -> new HallNotFoundException(id));
    }

    private HallResponse save(Hall hall) {
        try {
            return HallResponse.from(halls.saveAndFlush(hall));
        } catch (DataAccessException ex) {
            Throwable cause = ex.getMostSpecificCause();
            if (cause instanceof SQLException && String.valueOf(cause.getMessage()).contains("UNIQUE constraint failed: halls.name")) {
                throw new DuplicateHallNameException(hall.getName());
            }
            throw ex;
        }
    }
}
