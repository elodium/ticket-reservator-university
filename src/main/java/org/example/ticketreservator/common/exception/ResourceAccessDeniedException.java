package org.example.ticketreservator.common.exception;

public abstract class ResourceAccessDeniedException extends RuntimeException {

    protected ResourceAccessDeniedException(String message) {
        super(message);
    }
}
