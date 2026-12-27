package com.airline.reservation.repository;

import com.airline.reservation.entity.Airport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository for Airport entity persistence operations.
 */
public interface AirportRepository extends JpaRepository<Airport, Long> {

    Optional<Airport> findByIataCode(String iataCode);

    Optional<Airport> findByIcaoCode(String icaoCode);

    boolean existsByIataCode(String iataCode);

    boolean existsByIcaoCode(String icaoCode);
}
