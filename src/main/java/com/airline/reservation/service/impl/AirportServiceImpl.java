package com.airline.reservation.service.impl;

import com.airline.reservation.entity.Airport;
import com.airline.reservation.repository.AirportRepository;
import com.airline.reservation.service.AirportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Default implementation of {@link AirportService} with null/blank guards for optional ICAO lookups.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AirportServiceImpl implements AirportService {

    private final AirportRepository airportRepository;

    @Override
    public Optional<Airport> findByIcaoCode(String icaoCode) {
        if (icaoCode == null || icaoCode.isBlank()) {
            return Optional.empty();
        }
        return airportRepository.findByIcaoCode(icaoCode.trim());
    }

    @Override
    public boolean existsByIcaoCode(String icaoCode) {
        if (icaoCode == null || icaoCode.isBlank()) {
            return false;
        }
        return airportRepository.existsByIcaoCode(icaoCode.trim());
    }
}
