package com.airline.reservation.service;

import com.airline.reservation.entity.Airline;
import com.airline.reservation.repository.AirlineRepository;
import com.airline.reservation.service.impl.AirlineServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirlineServiceImplTest {

    @Mock
    private AirlineRepository airlineRepository;

    @InjectMocks
    private AirlineServiceImpl airlineService;

    @Test
    @DisplayName("findByIcaoCode returns empty without querying repository when ICAO is null or blank")
    void findByIcaoCodeGuardsNullAndBlank() {
        assertTrue(airlineService.findByIcaoCode(null).isEmpty());
        assertTrue(airlineService.findByIcaoCode("").isEmpty());
        assertTrue(airlineService.findByIcaoCode("   ").isEmpty());

        verifyNoInteractions(airlineRepository);
    }

    @Test
    @DisplayName("findByIcaoCode trims and delegates non-blank ICAO codes")
    void findByIcaoCodeDelegatesTrimmedValue() {
        Airline airline = new Airline();
        airline.setIataCode("6E");
        airline.setIcaoCode("IGO");
        when(airlineRepository.findByIcaoCode("IGO")).thenReturn(Optional.of(airline));

        Optional<Airline> result = airlineService.findByIcaoCode(" IGO ");

        assertTrue(result.isPresent());
        assertEquals("6E", result.get().getIataCode());
        verify(airlineRepository).findByIcaoCode("IGO");
    }

    @Test
    @DisplayName("existsByIcaoCode returns false without querying repository when ICAO is null or blank")
    void existsByIcaoCodeGuardsNullAndBlank() {
        assertFalse(airlineService.existsByIcaoCode(null));
        assertFalse(airlineService.existsByIcaoCode(""));
        assertFalse(airlineService.existsByIcaoCode("   "));

        verifyNoInteractions(airlineRepository);
    }

    @Test
    @DisplayName("existsByIcaoCode trims and delegates non-blank ICAO codes")
    void existsByIcaoCodeDelegatesTrimmedValue() {
        when(airlineRepository.existsByIcaoCode("AIC")).thenReturn(true);

        assertTrue(airlineService.existsByIcaoCode(" AIC "));
        verify(airlineRepository).existsByIcaoCode("AIC");
    }
}
