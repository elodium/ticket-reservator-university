package org.example.ticketreservator.hall;

public record HallResponse(Long id, String name) {

    static HallResponse from(Hall hall) {
        return new HallResponse(hall.getId(), hall.getName());
    }
}
