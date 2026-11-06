-- An individual service can own many checklists. A checklist can belong to one service.
ALTER TABLE inspection_checklists
    ADD COLUMN IF NOT EXISTS service_id BIGINT;

ALTER TABLE inspection_checklists
    ADD CONSTRAINT inspection_checklists_service_id_fk
    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE RESTRICT;

CREATE INDEX IF NOT EXISTS inspection_checklists_service_id_index
    ON inspection_checklists(service_id);
