
-- Add new column 'isRequired'

ALTER TABLE `Network`.`ConnectionRule_DataField` ADD COLUMN isRequired VARCHAR(5) DEFAULT 'O' AFTER fieldType;