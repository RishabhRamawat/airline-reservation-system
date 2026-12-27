package com.airline.reservation.service;

import com.airline.reservation.entity.Airline;

import java.util.Optional;

/**
 * Service contract for guarded Airline lookup operations.
 */
public interface AirlineService {

    /**
     * Looks up an airline by its optional ICAO code.
     * Returns empty immediately when the input is null or blank to avoid querying {@code IS NULL}.
     */
    Optional<Airline> findByIcaoCode(String icaoCode);

    /**
     * Checks whether an airline exists with the given optional ICAO code.
     * Returns {@code false} immediately when the input is null or blank to avoid querying {@code IS NULL}.
     */
    boolean existsByIcaoCode(String icaoCode);
}
