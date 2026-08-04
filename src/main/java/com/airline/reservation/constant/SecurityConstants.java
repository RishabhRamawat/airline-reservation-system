package com.airline.reservation.constant;

/**
 * Centralizes authentication-related constants.
 * Property keys reference values defined in application configuration.
 */
public final class SecurityConstants {

    private SecurityConstants() {
    }

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String TOKEN_TYPE = "Bearer";

    // Application property keys for JWT configuration
    public static final String JWT_SECRET_KEY = "${jwt.secret}";
    public static final String JWT_EXPIRATION_KEY = "${jwt.expiration}";
}
