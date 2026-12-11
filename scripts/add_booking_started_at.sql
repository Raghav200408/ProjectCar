-- Adds bookings.started_at: the time when the technician selects Start Job.
-- bookings.completed_at already exists: it is set when the technician selects Complete Job.
-- Safe to run more than once.
ALTER TABLE public.bookings
    ADD COLUMN IF NOT EXISTS started_at timestamp with time zone;
