package com.airline.reservation.repository;

import com.airline.reservation.entity.Airline;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository for Airline entity persistence operations.
 */
public interface AirlineRepository extends JpaRepository<Airline, Long> {

    Optional<Airline> findByIataCode(String iataCode);

    Optional<Airline> findByIcaoCode(String icaoCode);

    boolean existsByIataCode(String iataCode);

    boolean existsByIcaoCode(String icaoCode);
}
