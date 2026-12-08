
-- =========================================================
-- CAR-HMS DATABASE SCHEMA
-- Livrable 3 - Infrastructure et système complet
-- PostgreSQL 17
-- =========================================================

-- ---------------------------------------------------------
-- 1. HIKERS
-- ---------------------------------------------------------

CREATE TABLE IF NOT EXISTS hikers (
    id VARCHAR(36) PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,

    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    address TEXT NOT NULL,

    date_of_birth DATE NOT NULL,

    emergency_contact_name VARCHAR(200) NOT NULL,
    emergency_contact_phone VARCHAR(30) NOT NULL,

    skill_level VARCHAR(20) NOT NULL
        CHECK (skill_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),

    membership_status VARCHAR(20) NOT NULL
        CHECK (membership_status IN ('ACTIVE', 'INACTIVE')),

    waiver_accepted BOOLEAN NOT NULL,
    guardian_name VARCHAR(200),

    certification_number VARCHAR(100),
    certification_issue_date DATE,
    certification_expiry_date DATE,
    certification_level VARCHAR(20)
        CHECK (
            certification_level IS NULL
            OR certification_level IN ('LEVEL_1', 'LEVEL_2', 'LEVEL_3')
        ),

    CHECK (
        (certification_number IS NULL
         AND certification_issue_date IS NULL
         AND certification_expiry_date IS NULL
         AND certification_level IS NULL)
        OR
        (certification_number IS NOT NULL
         AND certification_issue_date IS NOT NULL
         AND certification_expiry_date IS NOT NULL
         AND certification_level IS NOT NULL)
    )
);

-- ---------------------------------------------------------
-- 1B. HIKER ROLES
-- ---------------------------------------------------------

CREATE TABLE IF NOT EXISTS hiker_roles (
    hiker_id VARCHAR(36) NOT NULL
        REFERENCES hikers(id) ON DELETE CASCADE,

    role VARCHAR(20) NOT NULL
        CHECK (role IN ('HIKER', 'ADMIN')),

    PRIMARY KEY (hiker_id, role)
);

-- Assign the default role to existing accounts.
INSERT INTO hiker_roles (hiker_id, role)
SELECT id, 'HIKER'
FROM hikers
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------
-- 2. INVITATION CODES
-- ---------------------------------------------------------

CREATE TABLE IF NOT EXISTS invitation_codes (
    code VARCHAR(100) PRIMARY KEY,
    used BOOLEAN NOT NULL DEFAULT FALSE
);

-- ---------------------------------------------------------
-- 3. TRAILS
-- ---------------------------------------------------------

CREATE TABLE IF NOT EXISTS trails (
    id VARCHAR(100) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,

    difficulty VARCHAR(20) NOT NULL
        CHECK (difficulty IN ('EASY', 'MODERATE', 'DIFFICULT')),

    hiking_permitted BOOLEAN NOT NULL,

    open_season_start VARCHAR(7) NOT NULL,
    open_season_end VARCHAR(7) NOT NULL,

    starting_point TEXT NOT NULL,
    surface VARCHAR(255) NOT NULL,
    parking_available BOOLEAN NOT NULL
);

-- ---------------------------------------------------------
-- 4. HIKES
-- ---------------------------------------------------------

CREATE TABLE IF NOT EXISTS hikes (
    id VARCHAR(36) PRIMARY KEY,

    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,

    trail_id VARCHAR(100) NOT NULL
        REFERENCES trails(id),

    trail_name VARCHAR(255) NOT NULL,
    trail_difficulty VARCHAR(20) NOT NULL,
    trail_starting_point TEXT NOT NULL,

    organizer_id VARCHAR(36) NOT NULL
        REFERENCES hikers(id),

    hike_date DATE NOT NULL,
    start_time TIME NOT NULL,
    duration_minutes INTEGER NOT NULL
        CHECK (duration_minutes > 0),

    registration_deadline TIMESTAMP NOT NULL,

    capacity_total INTEGER NOT NULL
        CHECK (capacity_total > 0),

    capacity_taken INTEGER NOT NULL DEFAULT 0
        CHECK (capacity_taken >= 0 AND capacity_taken <= capacity_total),

    status VARCHAR(20) NOT NULL
        CHECK (
            status IN (
                'OPEN',
                'FULL',
                'CLOSED',
                'CANCELLED',
                'COMPLETED'
            )
        ),

    cancellation_reason TEXT,

    created_at TIMESTAMP NOT NULL
);

-- ---------------------------------------------------------
-- 5. HIKE STATUS HISTORY
-- ---------------------------------------------------------

CREATE TABLE IF NOT EXISTS hike_status_history (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    hike_id VARCHAR(36) NOT NULL
        REFERENCES hikes(id) ON DELETE CASCADE,

    previous_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,

    changed_by VARCHAR(100) NOT NULL,
    changed_at TIMESTAMP NOT NULL
);

-- ---------------------------------------------------------
-- 6. REGISTRATIONS
-- ---------------------------------------------------------

CREATE TABLE IF NOT EXISTS registrations (
    id VARCHAR(36) PRIMARY KEY,

    hike_id VARCHAR(36) NOT NULL
        REFERENCES hikes(id),

    hiker_id VARCHAR(36) NOT NULL
        REFERENCES hikers(id),

    status VARCHAR(20) NOT NULL
        CHECK (status IN ('CONFIRMED', 'WAITLISTED', 'CANCELLED')),

    requested_at TIMESTAMP NOT NULL,

    CONSTRAINT unique_hike_hiker UNIQUE (hike_id, hiker_id)
);

-- ---------------------------------------------------------
-- 7. NOTIFICATIONS
-- ---------------------------------------------------------

CREATE TABLE IF NOT EXISTS notifications (
    id VARCHAR(36) PRIMARY KEY,

    recipient_email VARCHAR(255) NOT NULL,
    subject VARCHAR(500) NOT NULL,
    body TEXT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'SENT')),

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------
-- 8. INDEXES
-- ---------------------------------------------------------

CREATE INDEX IF NOT EXISTS idx_hikes_date
    ON hikes(hike_date);

CREATE INDEX IF NOT EXISTS idx_hikes_status
    ON hikes(status);

CREATE INDEX IF NOT EXISTS idx_hikes_trail
    ON hikes(trail_id);

CREATE INDEX IF NOT EXISTS idx_hikes_organizer
    ON hikes(organizer_id);

CREATE INDEX IF NOT EXISTS idx_registrations_hike
    ON registrations(hike_id);

CREATE INDEX IF NOT EXISTS idx_registrations_hiker
    ON registrations(hiker_id);

CREATE INDEX IF NOT EXISTS idx_registrations_status
    ON registrations(status);

CREATE INDEX IF NOT EXISTS idx_hike_history
    ON hike_status_history(hike_id);

CREATE INDEX IF NOT EXISTS idx_notifications_status
    ON notifications(status);
