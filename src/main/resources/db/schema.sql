-- ============================================================================
-- Ashok IT Counsellors Portal - Initial schema
-- Database: counsellor_portal (MySQL 8)
-- Safe to run on a fresh or existing database: uses IF NOT EXISTS and never
-- drops or deletes existing user records.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS counsellor_portal
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE counsellor_portal;

CREATE TABLE IF NOT EXISTS counsellors (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    name            VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL,
    password        VARCHAR(255) NOT NULL,
    phone           VARCHAR(15)  NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    role            VARCHAR(20)  NOT NULL DEFAULT 'COUNSELLOR',
    created_at      DATETIME     NOT NULL,
    updated_at      DATETIME     NULL,
    last_login_at   DATETIME     NULL,
    gender          VARCHAR(20)  NULL,
    date_of_birth   DATE         NULL,
    designation     VARCHAR(100) NULL,
    department      VARCHAR(100) NULL,
    address         VARCHAR(255) NULL,
    city            VARCHAR(100) NULL,
    state           VARCHAR(100) NULL,
    country         VARCHAR(100) NULL,
    postal_code     VARCHAR(10)  NULL,
    profile_image   VARCHAR(255) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_counsellors_email (email),
    KEY idx_counsellors_status (status),
    KEY idx_counsellors_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
