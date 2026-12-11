-- Remove the single-device login table. The backend and frontend no longer use it:
-- a user can be signed in on more than one device again.
-- Safe to run more than once. The backend can be running.

DROP TABLE IF EXISTS user_sessions;

-- The travel-time scheduler tables (also removed by revert_travel_time_scheduling.sql).
DROP TABLE IF EXISTS service_vehicles;
DROP TABLE IF EXISTS customer_addresses;
