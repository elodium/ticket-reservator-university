package org.example.ticketreservator.screening;

import org.example.ticketreservator.common.exception.ResourceConflictException;

public class ScheduledResourceException extends ResourceConflictException {

    public ScheduledResourceException(String resource, long id) {
        super(resource + " " + id + " is used by a screening");
    }
}
