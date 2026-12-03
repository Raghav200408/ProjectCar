BEGIN;

DROP INDEX IF EXISTS public.idx_bookings_group_reference;
ALTER TABLE public.bookings
    DROP COLUMN IF EXISTS booking_group_reference;

COMMIT;