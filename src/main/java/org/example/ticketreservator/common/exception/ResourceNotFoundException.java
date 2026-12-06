package org.example.ticketreservator.common.exception;

/**
 * Base class for "entity does not exist" errors. Every subclass is translated
 * to HTTP 404 by {@link GlobalExceptionHandler}, so a new entity only needs its
 * own subclass and no change in the handler.
 */
public abstract class ResourceNotFoundException extends RuntimeException {

    protected ResourceNotFoundException(String message) {
        super(message);
    }
}
