CREATE TABLE notes
(
    id              VARCHAR(255) NOT NULL,
    campaign_id     INTEGER      NOT NULL,
    storage_node_id INTEGER      NOT NULL,
    content         TEXT,
    CONSTRAINT pk_notes PRIMARY KEY (id)
);

ALTER TABLE notes
    ADD CONSTRAINT uk_note_campaign UNIQUE (campaign_id, id);

ALTER TABLE notes
    ADD CONSTRAINT FK_NOTES_ON_CAMPAIGN FOREIGN KEY (campaign_id) REFERENCES campaigns (id);

ALTER TABLE notes
    ADD CONSTRAINT FK_NOTES_ON_STORAGE_NODE FOREIGN KEY (storage_node_id) REFERENCES storage_nodes (id);