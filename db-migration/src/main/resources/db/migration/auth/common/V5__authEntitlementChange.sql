ALTER TABLE `Client`
  ADD COLUMN `networkParticipantId` INT(11) NULL DEFAULT NULL AFTER `clientType`;

UPDATE Client set networkParticipantId = 119;

