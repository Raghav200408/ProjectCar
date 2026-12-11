-- Inspection videos stored in Cloudinary. Hibernate (ddl-auto=update) also creates this table;
-- this script is for databases that are managed by hand.
CREATE TABLE IF NOT EXISTS booking_inspection_media (
    id                    bigserial PRIMARY KEY,
    booking_id            bigint       NOT NULL REFERENCES bookings (id),
    checklist_item_id     bigint       NOT NULL REFERENCES inspection_checklist_items (id),
    technician_profile_id bigint       NOT NULL REFERENCES technician_profiles (id),
    kind                  varchar(10)  NOT NULL DEFAULT 'video',
    public_id             varchar(255) NOT NULL UNIQUE,
    resource_version      varchar(30)  NOT NULL,
    format                varchar(20),
    size_bytes            bigint       NOT NULL,
    duration_seconds      double precision,
    created_at            timestamptz  NOT NULL DEFAULT now(),
    deleted_at            timestamptz,
    destroyed_at          timestamptz
);
CREATE INDEX IF NOT EXISTS booking_inspection_media_booking_item
    ON booking_inspection_media (booking_id, checklist_item_id);
