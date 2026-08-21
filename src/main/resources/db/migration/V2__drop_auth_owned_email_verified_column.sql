-- V2__drop_auth_owned_email_verified_column.sql
-- Safely drop legacy authentication columns as auth credentials and verification state are exclusively owned by the Authentication Microservice

ALTER TABLE users DROP COLUMN IF EXISTS email_verified;
ALTER TABLE users DROP COLUMN IF EXISTS password;
