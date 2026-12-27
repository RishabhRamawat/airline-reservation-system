package com.airline.reservation.repository;

import com.airline.reservation.entity.Airline;
import com.airline.reservation.entity.Airport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AirlineAirportRepositoryTest {

    @Autowired
    private AirlineRepository airlineRepository;

    @Autowired
    private AirportRepository airportRepository;

    @Test
    @DisplayName("Should persist multiple airlines with null ICAO code and alphanumeric IATA code")
    void shouldPersistMultipleAirlinesWithNullIcaoCode() {
        Airline first = new Airline();
        first.setName("IndiGo Test");
        first.setIataCode("6E");
        first.setIcaoCode(null);

        Airline second = new Airline();
        second.setName("Air Arabia Test");
        second.setIataCode("G9");
        second.setIcaoCode(null);

        Airline savedFirst = airlineRepository.saveAndFlush(first);
        Airline savedSecond = airlineRepository.saveAndFlush(second);

        assertTrue(savedFirst.isActive());
        assertTrue(savedSecond.isActive());
        assertNotNull(savedFirst.getCreatedAt());
        assertNotNull(savedFirst.getUpdatedAt());
        assertTrue(airlineRepository.findByIataCode("6E").isPresent());
        assertTrue(airlineRepository.findByIataCode("G9").isPresent());
    }

    @Test
    @DisplayName("Should persist airport with valid IANA timezone and null ICAO code")
    void shouldPersistAirportWithValidTimezone() {
        Airport airport = new Airport();
        airport.setName("Indira Gandhi International Airport");
        airport.setIataCode("DEL");
        airport.setIcaoCode(null);
        airport.setCity("New Delhi");
        airport.setState("Delhi");
        airport.setCountry("India");
        airport.setTimezone("Asia/Kolkata");

        Airport saved = airportRepository.saveAndFlush(airport);

        assertTrue(saved.isActive());
        assertNull(saved.getIcaoCode());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
        assertTrue(airportRepository.findByIataCode("DEL").isPresent());
    }

    @Test
    @DisplayName("Should persist multiple airports with null ICAO codes")
    void shouldPersistMultipleAirportsWithNullIcaoCode() {
        Airport first = new Airport();
        first.setName("Indira Gandhi International Airport");
        first.setIataCode("DEL");
        first.setIcaoCode(null);
        first.setCity("New Delhi");
        first.setState("Delhi");
        first.setCountry("India");
        first.setTimezone("Asia/Kolkata");

        Airport second = new Airport();
        second.setName("Chhatrapati Shivaji Maharaj International Airport");
        second.setIataCode("BOM");
        second.setIcaoCode(null);
        second.setCity("Mumbai");
        second.setState("Maharashtra");
        second.setCountry("India");
        second.setTimezone("Asia/Kolkata");

        Airport savedFirst = airportRepository.saveAndFlush(first);
        Airport savedSecond = airportRepository.saveAndFlush(second);

        assertNull(savedFirst.getIcaoCode());
        assertNull(savedSecond.getIcaoCode());
        assertTrue(airportRepository.findByIataCode("DEL").isPresent());
        assertTrue(airportRepository.findByIataCode("BOM").isPresent());
    }

    @Test
    @DisplayName("Should reject duplicate airline IATA codes")
    void shouldRejectDuplicateAirlineIataCode() {
        Airline first = new Airline();
        first.setName("IndiGo First");
        first.setIataCode("6E");
        first.setIcaoCode("IGO");
        airlineRepository.saveAndFlush(first);

        Airline duplicate = new Airline();
        duplicate.setName("IndiGo Duplicate");
        duplicate.setIataCode("6E");
        duplicate.setIcaoCode("IGD");

        assertThrows(DataIntegrityViolationException.class, () -> airlineRepository.saveAndFlush(duplicate));
    }

    @Test
    @DisplayName("Should reject airline IATA code exceeding column length (ABC)")
    void shouldRejectOverlongAirlineIataCode() {
        Airline overlong = new Airline();
        overlong.setName("Overlong Airline");
        overlong.setIataCode("ABC");
        overlong.setIcaoCode("OVL");

        assertThrows(DataIntegrityViolationException.class, () -> airlineRepository.saveAndFlush(overlong));
    }

    @Test
    @DisplayName("Should reject airport with invalid or blank timezone")
    void shouldRejectAirportWithInvalidTimezone() {
        Airport blankTz = new Airport();
        blankTz.setName("Test Airport");
        blankTz.setIataCode("TST");
        blankTz.setCity("Test City");
        blankTz.setState("Test State");
        blankTz.setCountry("Test Country");
        blankTz.setTimezone("   ");

        InvalidDataAccessApiUsageException blankException = assertThrows(
                InvalidDataAccessApiUsageException.class,
                () -> airportRepository.saveAndFlush(blankTz)
        );
        assertInstanceOf(IllegalArgumentException.class, blankException.getCause());

        Airport invalidTz = new Airport();
        invalidTz.setName("Test Airport 2");
        invalidTz.setIataCode("TSX");
        invalidTz.setCity("Test City");
        invalidTz.setState("Test State");
        invalidTz.setCountry("Test Country");
        invalidTz.setTimezone("Mars/Olympus_Mons");

        InvalidDataAccessApiUsageException invalidException = assertThrows(
                InvalidDataAccessApiUsageException.class,
                () -> airportRepository.saveAndFlush(invalidTz)
        );
        assertInstanceOf(IllegalArgumentException.class, invalidException.getCause());
    }
}
