package tn.softcare.collaborationservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when the current user attempts an action they are not authorized for.
 * Maps to HTTP 403 (Forbidden), NOT 401 (Unauthorized).
 *
 * Replaces the previous anti-pattern of wrapping
 * java.nio.file.AccessDeniedException
 * in RuntimeException, which was incorrect and untestable.
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
