-- Service location of a booking: where the customer wants the work done.
-- The customer gives it when booking. Managers and technicians see it, with a Google Maps link.
--
-- Hibernate (ddl-auto=update) also adds these columns. This script is for databases managed by hand.
-- Safe to run more than once. On a database that already has the columns, it changes nothing.
-- Bookings made before this change keep empty location columns.

ALTER TABLE bookings ADD COLUMN IF NOT EXISTS service_address varchar(500);
ALTER TABLE bookings ADD COLUMN IF NOT EXISTS address_details varchar(200);
ALTER TABLE bookings ADD COLUMN IF NOT EXISTS landmark        varchar(200);
ALTER TABLE bookings ADD COLUMN IF NOT EXISTS latitude        double precision;
ALTER TABLE bookings ADD COLUMN IF NOT EXISTS longitude       double precision;
ALTER TABLE bookings ADD COLUMN IF NOT EXISTS place_id        varchar(300);
