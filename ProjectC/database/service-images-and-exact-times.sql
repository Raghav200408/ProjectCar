BEGIN;

ALTER TABLE services
    ADD COLUMN IF NOT EXISTS image_url text;

ALTER TABLE service_catalogs
    ADD COLUMN IF NOT EXISTS image_url text;

ALTER TABLE bookings
    DROP CONSTRAINT IF EXISTS bookings_preferred_time_check;

ALTER TABLE bookings
    ADD CONSTRAINT bookings_preferred_time_check
    CHECK (
        preferred_time IN ('morning', 'afternoon', 'no_preference')
        OR preferred_time ~ '^(0[1-9]|1[0-2]):[0-5][0-9] (AM|PM)$'
    );

COMMIT;
