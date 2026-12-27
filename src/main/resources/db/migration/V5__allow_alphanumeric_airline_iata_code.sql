-- V5__allow_alphanumeric_airline_iata_code.sql
-- Relax airlines.iata_code CHECK constraint to allow uppercase alphanumeric IATA codes (e.g., 6E, G9, U2).
-- Note: MySQL 8.0.16+ enforces CHECK constraints; DROP CHECK + ADD CONSTRAINT executes in a single ALTER TABLE.

ALTER TABLE airlines
    DROP CHECK chk_airlines_iata_code_format,
    ADD CONSTRAINT chk_airlines_iata_code_format
        CHECK (REGEXP_LIKE(iata_code, '^[A-Z0-9]{2}$', 'c'));
