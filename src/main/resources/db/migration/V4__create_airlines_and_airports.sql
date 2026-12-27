-- V4__create_airlines_and_airports.sql
-- Create airlines and airports master data tables for the Airline Reservation System

CREATE TABLE airlines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    iata_code CHAR(2) NOT NULL,
    icao_code CHAR(3) NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_airlines_iata_code UNIQUE (iata_code),
    CONSTRAINT uk_airlines_icao_code UNIQUE (icao_code),
    CONSTRAINT chk_airlines_iata_code_format CHECK (REGEXP_LIKE(iata_code, '^[A-Z]{2}$', 'c')),
    CONSTRAINT chk_airlines_icao_code_format CHECK (icao_code IS NULL OR REGEXP_LIKE(icao_code, '^[A-Z]{3}$', 'c'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE airports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    iata_code CHAR(3) NOT NULL,
    icao_code CHAR(4) NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL,
    timezone VARCHAR(50) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_airports_iata_code UNIQUE (iata_code),
    CONSTRAINT uk_airports_icao_code UNIQUE (icao_code),
    CONSTRAINT chk_airports_iata_code_format CHECK (REGEXP_LIKE(iata_code, '^[A-Z]{3}$', 'c')),
    CONSTRAINT chk_airports_icao_code_format CHECK (icao_code IS NULL OR REGEXP_LIKE(icao_code, '^[A-Z]{4}$', 'c'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
