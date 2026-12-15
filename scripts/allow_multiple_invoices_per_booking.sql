-- Run once on existing PostgreSQL databases before deploying the new invoice code.
-- Hibernate ddl-auto=update does not remove the old unique constraint.
DO $$
DECLARE constraint_name text;
BEGIN
    FOR constraint_name IN
        SELECT c.conname
        FROM pg_constraint c
        WHERE c.conrelid = 'public.invoices'::regclass
          AND c.contype = 'u'
          AND c.conkey = ARRAY[
              (SELECT attnum FROM pg_attribute
               WHERE attrelid = 'public.invoices'::regclass AND attname = 'booking_id')
          ]::smallint[]
    LOOP
        EXECUTE format('ALTER TABLE public.invoices DROP CONSTRAINT %I', constraint_name);
    END LOOP;
END $$;

CREATE INDEX IF NOT EXISTS invoices_booking_id_idx ON public.invoices (booking_id);
