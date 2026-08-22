-- V3__drop_legacy_otp_table_if_exists.sql
-- Safely drop legacy OTP tables as OTP generation, persistence, and verification are exclusively owned by the Authentication Microservice

DROP TABLE IF EXISTS otp_verifications;
DROP TABLE IF EXISTS otps;
