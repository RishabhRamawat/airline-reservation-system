package com.airline.reservation.service.impl;

import com.airline.reservation.entity.Airline;
import com.airline.reservation.repository.AirlineRepository;
import com.airline.reservation.service.AirlineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Default implementation of {@link AirlineService} with null/blank guards for optional ICAO lookups.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AirlineServiceImpl implements AirlineService {

    private final AirlineRepository airlineRepository;

    @Override
    public Optional<Airline> findByIcaoCode(String icaoCode) {
        if (icaoCode == null || icaoCode.isBlank()) {
            return Optional.empty();
        }
        return airlineRepository.findByIcaoCode(icaoCode.trim());
    }

    @Override
    public boolean existsByIcaoCode(String icaoCode) {
        if (icaoCode == null || icaoCode.isBlank()) {
            return false;
        }
        return airlineRepository.existsByIcaoCode(icaoCode.trim());
    }
}
