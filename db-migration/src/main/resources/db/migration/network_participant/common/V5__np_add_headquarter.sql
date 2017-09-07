ALTER TABLE `NetworkParticipant`
	ADD COLUMN `headquarter` TINYINT(1) NOT NULL DEFAULT '0' AFTER `registered`;

UPDATE `NetworkParticipant` SET `headquarter` = 1 WHERE `globalParentId` IS NOT NULL;