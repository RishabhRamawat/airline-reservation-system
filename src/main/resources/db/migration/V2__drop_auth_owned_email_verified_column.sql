-- V2__drop_auth_owned_email_verified_column.sql
-- Safely drop legacy authentication columns if they exist (MySQL 8.0 compatible).
-- Auth credentials and verification state are exclusively owned by the Authentication Microservice.

SET @drop_email_verified_sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM INFORMATION_SCHEMA.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE()
              AND TABLE_NAME = 'users'
              AND COLUMN_NAME = 'email_verified'
        ),
        'ALTER TABLE users DROP COLUMN email_verified',
        'SELECT 1'
    )
);
PREPARE stmt FROM @drop_email_verified_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @drop_password_sql = (
    SELECT IF(
        EXISTS (
            SELECT 1
            FROM INFORMATION_SCHEMA.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE()
              AND TABLE_NAME = 'users'
              AND COLUMN_NAME = 'password'
        ),
        'ALTER TABLE users DROP COLUMN password',
        'SELECT 1'
    )
);
PREPARE stmt FROM @drop_password_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
