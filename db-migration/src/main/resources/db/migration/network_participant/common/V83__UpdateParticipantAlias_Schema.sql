
-- Add new column shared and default it to 0
ALTER TABLE `Network`.`ParticipantAlias` ADD COLUMN `shared` tinyint(1) DEFAULT 0;
