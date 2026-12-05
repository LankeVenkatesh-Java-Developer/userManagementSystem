-- ============================================================================
-- Ashok IT Counsellors Portal - Migration script
-- Apply manually against an existing counsellor_portal database.
-- Idempotent: safe to run multiple times. Never deletes existing records.
-- ============================================================================

USE counsellor_portal;

-- Counsellors table (created by schema.sql on fresh installs; this block keeps
-- the migration self-contained for existing databases).
CREATE TABLE IF NOT EXISTS counsellors (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    name            VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL,
    password        VARCHAR(255) NOT NULL,
    phone           VARCHAR(15)  NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at      DATETIME     NOT NULL,
    updated_at      DATETIME     NULL,
    last_login_at   DATETIME     NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_counsellors_email (email),
    KEY idx_counsellors_status (status),
    KEY idx_counsellors_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Backfill created_at for legacy rows that may have NULL (defensive only).
UPDATE counsellors SET created_at = NOW() WHERE created_at IS NULL;

-- If you are migrating a PRE-EXISTING counsellors table created before this
-- module, run the following ALTERs manually (MySQL does not support
-- ADD COLUMN IF NOT EXISTS). Skip any column that already exists:
--   ALTER TABLE counsellors ADD COLUMN last_login_at DATETIME NULL;
--   ALTER TABLE counsellors MODIFY COLUMN updated_at DATETIME NULL;
--   ALTER TABLE counsellors ADD UNIQUE KEY uk_counsellors_email (email);
--   ALTER TABLE counsellors ADD KEY idx_counsellors_status (status);
--   ALTER TABLE counsellors ADD KEY idx_counsellors_phone (phone);
--
-- Extended profile fields (all nullable, safe to add to live tables):
--   ALTER TABLE counsellors ADD COLUMN gender VARCHAR(20) NULL;
--   ALTER TABLE counsellors ADD COLUMN date_of_birth DATE NULL;
--   ALTER TABLE counsellors ADD COLUMN designation VARCHAR(100) NULL;
--   ALTER TABLE counsellors ADD COLUMN department VARCHAR(100) NULL;
--   ALTER TABLE counsellors ADD COLUMN address VARCHAR(255) NULL;
--   ALTER TABLE counsellors ADD COLUMN city VARCHAR(100) NULL;
--   ALTER TABLE counsellors ADD COLUMN state VARCHAR(100) NULL;
--   ALTER TABLE counsellors ADD COLUMN country VARCHAR(100) NULL;
--   ALTER TABLE counsellors ADD COLUMN postal_code VARCHAR(10) NULL;
--   ALTER TABLE counsellors ADD COLUMN profile_image VARCHAR(255) NULL;
--
-- RBAC role column (existing rows default to COUNSELLOR):
--   ALTER TABLE counsellors ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'COUNSELLOR';

-- Enquiries table (placeholder for the enquiry module; created empty so the
-- protected GET /api/v1/enquiries endpoint has a backing store).
CREATE TABLE IF NOT EXISTS enquiries (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    counsellor_id   BIGINT       NULL,
    student_name    VARCHAR(150) NOT NULL,
    student_email   VARCHAR(150) NULL,
    student_phone   VARCHAR(15)  NULL,
    course_interest VARCHAR(150) NULL,
    message         TEXT         NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'NEW',
    created_at      DATETIME     NOT NULL,
    PRIMARY KEY (id),
    KEY idx_enquiries_counsellor (counsellor_id),
    CONSTRAINT fk_enquiries_counsellor
        FOREIGN KEY (counsellor_id) REFERENCES counsellors (id)
        ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
