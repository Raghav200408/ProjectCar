-- Live booking progress and parts tracking (pause reason, part work status, technician notes and photo).
-- Hibernate (ddl-auto=update) also adds these columns. This script is for databases managed by hand.
-- Safe to run more than once. Existing parts get work_status 'pending'.

ALTER TABLE bookings      ADD COLUMN IF NOT EXISTS pause_reason     text;

ALTER TABLE booking_parts ADD COLUMN IF NOT EXISTS work_status      varchar(20) NOT NULL DEFAULT 'pending';
ALTER TABLE booking_parts ADD COLUMN IF NOT EXISTS technician_notes text;
ALTER TABLE booking_parts ADD COLUMN IF NOT EXISTS image_base64     text;
