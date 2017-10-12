CREATE TABLE IF NOT EXISTS `Module` (
  `code` varchar(70) NOT NULL DEFAULT '',
  `description` varchar(256) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`code`),
  UNIQUE KEY `code_UNIQUE` (`code`)
) ENGINE=InnoDB;

ALTER TABLE Module
  ADD COLUMN `rootPath` VARCHAR(256) NULL DEFAULT NULL;

CREATE TABLE `User` (
  `userId` INT(11) NOT NULL AUTO_INCREMENT,
  `login` varchar(256) NOT NULL,
  `networkParticipantId` INT(11) NULL DEFAULT NULL,
  `firstName` VARCHAR(35) NULL,
  `surName` VARCHAR(35) NULL,
  `companyName` VARCHAR(256) NULL,
  `emailAddress` VARCHAR(256) NULL,
  `primaryPhone` VARCHAR(35) NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`userId`)
) ENGINE=InnoDB AUTO_INCREMENT=100000;

CREATE TABLE `Role` (
  `role` varchar(70) NOT NULL,
  `module` VARCHAR(70) NOT NULL,
  `description` varchar(256) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`role`),
  FOREIGN KEY (`module`) REFERENCES `Module` (`code`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `Network`.`UserRole` (
  `userId` INT NOT NULL,
  `role` VARCHAR(70) NOT NULL,
  `effectiveStartDt` datetime DEFAULT CURRENT_TIMESTAMP,
  `effectiveEndDt` datetime DEFAULT NULL,
  `lastModifiedBy` VARCHAR(45) NULL,
  `lastModifiedDt` datetime DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`userId`) REFERENCES `User` (`userId`),
  FOREIGN KEY (`role`) REFERENCES `Role` (`role`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `Network`.`ClientRole` (
  `clientId` varchar(128) NOT NULL,
  `role` VARCHAR(70) NOT NULL,
  `effectiveStartDt` datetime DEFAULT CURRENT_TIMESTAMP,
  `effectiveEndDt` datetime DEFAULT NULL,
  `lastModifiedBy` VARCHAR(45) NULL,
  `lastModifiedDt` datetime DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`clientId`) REFERENCES `Client` (`clientId`),
  FOREIGN KEY (`role`) REFERENCES `Role` (`role`)
) ENGINE=InnoDB;


