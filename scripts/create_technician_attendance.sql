-- Daily technician attendance. Hibernate (ddl-auto=update) also creates this table;
-- this script is for databases that are managed by hand.
CREATE TABLE IF NOT EXISTS technician_attendance (
    id                    bigserial PRIMARY KEY,
    technician_profile_id bigint      NOT NULL REFERENCES technician_profiles (id),
    attendance_date       date        NOT NULL,
    status                varchar(10) NOT NULL CHECK (status IN ('present', 'absent', 'half_day')),
    half                  varchar(12) CHECK (half IN ('first_half', 'second_half')),
    note                  varchar(200),
    marked_by_user_id     bigint      NOT NULL,
    marked_at             timestamptz NOT NULL,
    CONSTRAINT technician_attendance_tech_date_unique UNIQUE (technician_profile_id, attendance_date)
);
CREATE INDEX IF NOT EXISTS technician_attendance_date ON technician_attendance (attendance_date);
