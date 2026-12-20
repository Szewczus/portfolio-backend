-- Blocks repeated messages. Null for messages saved before this column existed
ALTER TABLE contact
    ADD COLUMN fingerprint VARCHAR(64),
    ADD CONSTRAINT contact_fingerprint_key UNIQUE (fingerprint);
