ALTER TABLE public.vehicles
    ADD COLUMN IF NOT EXISTS front_ride_height_rh_mm integer,
    ADD COLUMN IF NOT EXISTS front_ride_height_lh_mm integer,
    ADD COLUMN IF NOT EXISTS rear_ride_height_rh_mm integer,
    ADD COLUMN IF NOT EXISTS rear_ride_height_lh_mm integer;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'vehicles_front_ride_height_rh_positive') THEN
        ALTER TABLE public.vehicles ADD CONSTRAINT vehicles_front_ride_height_rh_positive
            CHECK (front_ride_height_rh_mm IS NULL OR front_ride_height_rh_mm > 0);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'vehicles_front_ride_height_lh_positive') THEN
        ALTER TABLE public.vehicles ADD CONSTRAINT vehicles_front_ride_height_lh_positive
            CHECK (front_ride_height_lh_mm IS NULL OR front_ride_height_lh_mm > 0);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'vehicles_rear_ride_height_rh_positive') THEN
        ALTER TABLE public.vehicles ADD CONSTRAINT vehicles_rear_ride_height_rh_positive
            CHECK (rear_ride_height_rh_mm IS NULL OR rear_ride_height_rh_mm > 0);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'vehicles_rear_ride_height_lh_positive') THEN
        ALTER TABLE public.vehicles ADD CONSTRAINT vehicles_rear_ride_height_lh_positive
            CHECK (rear_ride_height_lh_mm IS NULL OR rear_ride_height_lh_mm > 0);
    END IF;
END $$;
