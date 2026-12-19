-- Existing texts are English. Polish ones are optional, the API falls back to English.
ALTER TABLE experience RENAME COLUMN position TO position_en;
ALTER TABLE experience RENAME COLUMN project_description TO project_description_en;
ALTER TABLE experience ADD COLUMN position_pl VARCHAR(255);
ALTER TABLE experience ADD COLUMN project_description_pl TEXT;

ALTER TABLE experience_item RENAME COLUMN item TO item_en;
ALTER TABLE experience_item ADD COLUMN item_pl TEXT;
