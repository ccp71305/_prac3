CREATE DATABASE IF NOT EXISTS Network;

USE Network;

DROP TABLE IF EXISTS subscriptions;
DROP TABLE IF EXISTS subscription_actions;

CREATE TABLE `subscriptions` (
	`subscriptionId` INT(11) UNSIGNED NOT NULL AUTO_INCREMENT,
	`participantId` INT(11) UNSIGNED NOT NULL,
	`contextCode` VARCHAR(70) NULL DEFAULT NULL,
	PRIMARY KEY (`subscriptionId`),
	INDEX `NetworkParticipantId` (`participantId`)
)
COLLATE='utf8_general_ci'
ENGINE=InnoDB;


CREATE TABLE `subscription_actions` (
	`actionId` INT(10) UNSIGNED NOT NULL AUTO_INCREMENT,
	`subscriptionId` INT(10) UNSIGNED NOT NULL DEFAULT '0',
	`targetType` VARCHAR(70) NOT NULL DEFAULT '0',
	`targetId` VARCHAR(70) NOT NULL DEFAULT '0',
	PRIMARY KEY (`actionId`),
	INDEX `FK1_subscriptionId` (`subscriptionId`),
	CONSTRAINT `FK1_subscriptionId` FOREIGN KEY (`subscriptionId`) REFERENCES `subscriptions` (`subscriptionId`)
)
COLLATE='utf8_general_ci'
ENGINE=InnoDB;