-- Run once against the intended PostgreSQL database after deploying the code
-- that no longer uses these workshop board tables.
-- No CASCADE: an unexpected dependent object stops the script safely.
BEGIN;

DROP TABLE IF EXISTS public.workshop_job_events;
DROP TABLE IF EXISTS public.workshop_jobs;

COMMIT;
