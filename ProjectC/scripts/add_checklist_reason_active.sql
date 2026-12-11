-- Apply once to existing databases before deploying the reason update.
ALTER TABLE public.inspection_checklist_item_reasons
    ADD COLUMN IF NOT EXISTS active boolean NOT NULL DEFAULT true;
