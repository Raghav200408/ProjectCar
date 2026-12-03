ALTER TABLE public.vehicles
    ADD COLUMN IF NOT EXISTS image_base64 text;

COMMENT ON COLUMN public.vehicles.image_base64 IS
    'Customer-supplied vehicle picture encoded as a JPEG, PNG, or WebP data URL.';