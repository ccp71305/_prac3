ALTER TABLE `Client`
  ADD COLUMN `networkParticipantId` INT(11) NULL DEFAULT NULL;

UPDATE Client set networkParticipantId = 119 where 1=1;

