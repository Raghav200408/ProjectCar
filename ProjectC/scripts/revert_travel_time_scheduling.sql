-- Revert the travel-time scheduling feature (automatic technician assignment and service vehicles).
-- The managers assign technicians again, so every assignment must name a manager.
--
-- KEPT on purpose:
--   * bookings.service_address, address_details, landmark, latitude, longitude, place_id
--     (the customer's service location: the app stores it and shows it to managers and technicians).
--   * technician_attendance and workshop_holidays (separate features that are still in use).
--
-- Run this one time, with the backend stopped. It is safe to run again.
-- Take a backup first, for example:  pg_dump -U postgres -d Car -f car_before_revert.sql

BEGIN;

-- 1. Auto-assigned jobs have no manager. Give them to the first manager (lowest id),
--    and record this in the notes, so a manager can see it and use Reassign if necessary.
DO $$
DECLARE
    first_manager bigint;
BEGIN
    IF EXISTS (SELECT 1 FROM booking_assignments WHERE assigned_by_manager_id IS NULL) THEN
        SELECT id INTO first_manager FROM manager_profiles ORDER BY id LIMIT 1;
        IF first_manager IS NULL THEN
            RAISE EXCEPTION 'No manager profile exists. Create a manager, then run this script again.';
        END IF;

        UPDATE booking_assignments
        SET assigned_by_manager_id = first_manager,
            notes = concat_ws(E'\n', notes, 'Auto-assigned by the old scheduler (before the revert).'),
            updated_at = now()
        WHERE assigned_by_manager_id IS NULL;
    END IF;
END $$;

-- 2. Every assignment needs a manager again.
ALTER TABLE booking_assignments ALTER COLUMN assigned_by_manager_id SET NOT NULL;

-- 3. Service vehicles: only the travel-time scheduler used them.
DROP TABLE IF EXISTS service_vehicles;

-- 4. Saved customer addresses ("Home", "Work"): removed with the old location picker.
--    The location of each booking stays in the bookings table.
DROP TABLE IF EXISTS customer_addresses;

COMMIT;

-- Check (optional): both counts must be 0, and the last query must return no rows.
-- SELECT count(*) FROM booking_assignments WHERE assigned_by_manager_id IS NULL;
-- SELECT count(*) FROM information_schema.tables WHERE table_name IN ('service_vehicles', 'customer_addresses');
