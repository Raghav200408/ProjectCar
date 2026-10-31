-- Run once against the application's PostgreSQL database before restarting the backend.
ALTER TABLE bookings ADD COLUMN IF NOT EXISTS rescheduled_at timestamptz;
ALTER TABLE bookings ADD COLUMN IF NOT EXISTS previous_scheduled_at timestamptz;
ALTER TABLE bookings ADD COLUMN IF NOT EXISTS reschedule_reason text;
