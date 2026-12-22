# Database setup (PostgreSQL 16)

`CarDBDump.sql` contains the full schema and the shared test data (updated 2026-12-11).
It has no owner names and no grants, so you can load it with any PostgreSQL user.

## 1. Load the dump

**Caution:** Step 2 deletes the `Car` database if it exists. Make a backup first if you have data you want to keep.

1. Open a terminal in the `database` folder.
2. Make an empty database:
   ```
   dropdb -U postgres --if-exists Car
   createdb -U postgres Car
   ```
3. Load the dump:
   ```
   psql -U postgres -d Car -v ON_ERROR_STOP=1 -f CarDBDump.sql
   ```

## 2. Start the backend

Set these environment variables (for example in an IntelliJ run configuration), then start `ProjectCApplication`:

| Variable | Example |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/Car` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | your PostgreSQL password |
| `JWT_SECRET` | any random text of 32 characters or more |

Cloudinary variables are optional. Without them, only the video upload is off.

## 3. Start the frontend

1. In `projectcfrontend`, copy `.env.example` to `.env` and fill in the values.
2. Run `npm install`, then `npm run dev`.

## Test accounts in the dump

| Role | Email |
|---|---|
| Manager | manager@gmail.com |
| Technician | technician@gmail.com, mani@gmail.com |
| Customer | customer@gmail.com, asha@example.com |

Ask the team for the passwords.

## Scripts in `../scripts`

The dump already includes every script. Use the scripts only to update an older database by hand.

After deploying the version that removes the unused workshop board code, run
`scripts/drop_unused_workshop_tables.sql` manually against that database to remove
`workshop_job_events` and `workshop_jobs`. The script does not run at application startup.
