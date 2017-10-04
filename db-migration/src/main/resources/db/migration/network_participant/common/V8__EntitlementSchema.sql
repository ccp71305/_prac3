CREATE TABLE IF NOT EXISTS `Network`.`Entitlement` (
  `networkParticipantId` INT NOT NULL,
  `module` VARCHAR(70) NOT NULL,
  `effectiveStartDt` DATETIME NULL,
  `effectiveEndDt` DATETIME NULL,
  `lastModifiedBy` VARCHAR(45) NULL,
  `lastModifiedDt` VARCHAR(45) NULL,
  FOREIGN KEY (`NetworkParticipantId`) REFERENCES `NetworkParticipant` (`Id`),
  FOREIGN KEY (`module`) REFERENCES `Module` (`code`)
) ENGINE=InnoDB;

/** Adding column rootPath to  module - synonymous with the rootPath parameter in Drop Wizard Config... **/

ALTER TABLE Module
  ADD COLUMN `rootPath` VARCHAR(256) NULL DEFAULT NULL;



