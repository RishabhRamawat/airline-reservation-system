package com.airline.reservation.exception;

import lombok.Getter;
import org.springframework.http.HttpStatusCode;

/**
 * Exception thrown when the remote Authentication Microservice returns an error or is unreachable.
 */
@Getter
public class AuthServiceException extends RuntimeException {

    private final HttpStatusCode statusCode;

    public AuthServiceException(HttpStatusCode statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public AuthServiceException(HttpStatusCode statusCode, String message, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }
}
