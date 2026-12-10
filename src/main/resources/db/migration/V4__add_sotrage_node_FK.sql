ALTER TABLE notes
    DROP CONSTRAINT fk_notes_on_campaign;

ALTER TABLE notes
    ADD CONSTRAINT uk_note_storage_node UNIQUE (storage_node_id);

ALTER TABLE notes
    DROP COLUMN campaign_id;