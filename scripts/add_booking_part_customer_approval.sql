-- For databases managed without Hibernate ddl-auto=update.
-- Existing parts retain their previous processing state and are treated as approved.
ALTER TABLE public.booking_parts
    ADD COLUMN IF NOT EXISTS customer_approval varchar(20);

UPDATE public.booking_parts
SET customer_approval = 'approved'
WHERE customer_approval IS NULL;
