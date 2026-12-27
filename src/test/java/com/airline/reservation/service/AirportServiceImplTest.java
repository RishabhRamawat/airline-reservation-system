package com.airline.reservation.service;

import com.airline.reservation.entity.Airport;
import com.airline.reservation.repository.AirportRepository;
import com.airline.reservation.service.impl.AirportServiceImpl;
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
class AirportServiceImplTest {

    @Mock
    private AirportRepository airportRepository;

    @InjectMocks
    private AirportServiceImpl airportService;

    @Test
    @DisplayName("findByIcaoCode returns empty without querying repository when ICAO is null or blank")
    void findByIcaoCodeGuardsNullAndBlank() {
        assertTrue(airportService.findByIcaoCode(null).isEmpty());
        assertTrue(airportService.findByIcaoCode("").isEmpty());
        assertTrue(airportService.findByIcaoCode("   ").isEmpty());

        verifyNoInteractions(airportRepository);
    }

    @Test
    @DisplayName("findByIcaoCode trims and delegates non-blank ICAO codes")
    void findByIcaoCodeDelegatesTrimmedValue() {
        Airport airport = new Airport();
        airport.setIataCode("DEL");
        airport.setIcaoCode("VIDP");
        when(airportRepository.findByIcaoCode("VIDP")).thenReturn(Optional.of(airport));

        Optional<Airport> result = airportService.findByIcaoCode(" VIDP ");

        assertTrue(result.isPresent());
        assertEquals("DEL", result.get().getIataCode());
        verify(airportRepository).findByIcaoCode("VIDP");
    }

    @Test
    @DisplayName("existsByIcaoCode returns false without querying repository when ICAO is null or blank")
    void existsByIcaoCodeGuardsNullAndBlank() {
        assertFalse(airportService.existsByIcaoCode(null));
        assertFalse(airportService.existsByIcaoCode(""));
        assertFalse(airportService.existsByIcaoCode("   "));

        verifyNoInteractions(airportRepository);
    }

    @Test
    @DisplayName("existsByIcaoCode trims and delegates non-blank ICAO codes")
    void existsByIcaoCodeDelegatesTrimmedValue() {
        when(airportRepository.existsByIcaoCode("VABB")).thenReturn(true);

        assertTrue(airportService.existsByIcaoCode(" VABB "));
        verify(airportRepository).existsByIcaoCode("VABB");
    }
}
