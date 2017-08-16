CREATE DATABASE IF NOT EXISTS Network;

USE Network;

DROP TABLE IF EXISTS aliases;
DROP TABLE IF EXISTS alias_owner_types;
DROP TABLE IF EXISTS alias_referenced_types;

CREATE TABLE `alias_owner_types` (
	`ownerType` VARCHAR(35) NOT NULL,
	`active` TINYINT(1) UNSIGNED NOT NULL DEFAULT '1',
	`createdDateTime` DATETIME NULL,
	`createdBy` VARCHAR(35) NULL DEFAULT NULL,
	`lastModifiedDateTime` DATETIME NULL DEFAULT NULL,
	`lastModifiedBy` VARCHAR(35) NULL DEFAULT NULL,
	PRIMARY KEY (`ownerType`)
);


CREATE TABLE `alias_referenced_types` (
	`refType` VARCHAR(35) NOT NULL,
	`active` TINYINT(1) UNSIGNED NOT NULL DEFAULT '1',
	`createdDateTime` DATETIME NULL,
	`createdBy` VARCHAR(35) NULL DEFAULT NULL,
	`lastModifiedDateTime` DATETIME NULL DEFAULT NULL,
	`lastModifiedBy` VARCHAR(35) NULL DEFAULT NULL,
	PRIMARY KEY (`refType`)
);


CREATE TABLE `aliases` (
	`id` INT(11) UNSIGNED NOT NULL AUTO_INCREMENT,
	`ownerType` VARCHAR(35) NOT NULL,
	`ownerId` INT(11) UNSIGNED NOT NULL,
	`alias` VARCHAR(35) NOT NULL,
	`refType` VARCHAR(35) NOT NULL,
	`refId` INT(11) UNSIGNED NOT NULL,
	`prime` TINYINT(1) UNSIGNED NOT NULL DEFAULT '0',
	`active` TINYINT(1) UNSIGNED NOT NULL DEFAULT '1',
	`createdDate` DATETIME NULL DEFAULT NULL,
	`createdBy` VARCHAR(35) NULL DEFAULT NULL,
	`lastModifiedDate` DATETIME NULL DEFAULT NULL,
	`lastModifiedBy` VARCHAR(35) NULL DEFAULT NULL,
	PRIMARY KEY (`id`),
	UNIQUE INDEX (`ownerType`, `ownerId`, `alias`, `refType`),
	INDEX `ownerId` (`ownerId`),
	FOREIGN KEY (`ownerType`) REFERENCES `alias_owner_types` (`ownerType`),
	FOREIGN KEY (`refType`) REFERENCES `alias_referenced_types` (`refType`)
);

INSERT INTO `alias_owner_types` (`ownerType`) VALUES ('PARTICIPANT');
INSERT INTO `alias_owner_types` (`ownerType`) VALUES ('PARTNERSHIP');
INSERT INTO `alias_referenced_types` (`refType`) VALUES ('PARTICIPANT');
INSERT INTO `alias_referenced_types` (`refType`) VALUES ('LOCATION');

ALTER TABLE `aliases`
DROP FOREIGN KEY `aliases_ibfk_2`,
DROP FOREIGN KEY `aliases_ibfk_1`;

ALTER TABLE `aliases`
DROP COLUMN `createdBy`,
DROP COLUMN `createdDate`,
DROP INDEX `refType` ,
DROP INDEX `ownerType` , RENAME TO  `Alias` ;


DROP TABLE IF EXISTS `alias_referenced_types` ;

DROP TABLE IF EXISTS `alias_owner_types` ;
