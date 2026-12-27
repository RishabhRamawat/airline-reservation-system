package com.airline.reservation.service;

import com.airline.reservation.entity.Airport;

import java.util.Optional;

/**
 * Service contract for guarded Airport lookup operations.
 */
public interface AirportService {

    /**
     * Looks up an airport by its optional ICAO code.
     * Returns empty immediately when the input is null or blank to avoid querying {@code IS NULL}.
     */
    Optional<Airport> findByIcaoCode(String icaoCode);

    /**
     * Checks whether an airport exists with the given optional ICAO code.
     * Returns {@code false} immediately when the input is null or blank to avoid querying {@code IS NULL}.
     */
    boolean existsByIcaoCode(String icaoCode);
}
