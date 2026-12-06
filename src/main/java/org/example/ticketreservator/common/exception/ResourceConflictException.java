package org.example.ticketreservator.common.exception;

/**
 * Base class for business conflicts (duplicate data, forbidden state change).
 * Every subclass is translated to HTTP 409 by {@link GlobalExceptionHandler}.
 */
public abstract class ResourceConflictException extends RuntimeException {

    protected ResourceConflictException(String message) {
        super(message);
    }
}
