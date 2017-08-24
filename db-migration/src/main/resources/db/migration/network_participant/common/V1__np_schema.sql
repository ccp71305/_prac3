/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `Address` */

DROP TABLE IF EXISTS `Address`;

CREATE TABLE `Address` (
	`Id` INT(11) NOT NULL AUTO_INCREMENT,
	`NetworkParticipantId` INT(11) NULL DEFAULT NULL,
	`type` VARCHAR(35) NULL DEFAULT NULL,
	`street1` VARCHAR(35) NULL DEFAULT NULL,
	`street2` VARCHAR(35) NULL DEFAULT NULL,
	`street3` VARCHAR(35) NULL DEFAULT NULL,
	`street4` VARCHAR(35) NULL DEFAULT NULL,
	`city` VARCHAR(35) NULL DEFAULT NULL,
	`subdivision` VARCHAR(35) NULL DEFAULT NULL,
	`country` VARCHAR(35) NULL DEFAULT NULL,
	`latitude` VARCHAR(35) NULL DEFAULT NULL,
	`longitude` VARCHAR(35) NULL DEFAULT NULL,
	`geoLocationId` VARCHAR(35) NULL DEFAULT NULL,
	`url` VARCHAR(256) NULL DEFAULT NULL,
	`lastModifiedDate` DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
	`lastModifiedBy` VARCHAR(35) NULL DEFAULT NULL,
	PRIMARY KEY (`Id`),
	INDEX `NetworkParticipantId` (`NetworkParticipantId`),
	CONSTRAINT `Address_ibfk_1` FOREIGN KEY (`NetworkParticipantId`) REFERENCES `NetworkParticipant` (`Id`)
) ENGINE=InnoDB;

/*Table structure for table `Connections` */

DROP TABLE IF EXISTS `Connections`;

CREATE TABLE `Connections` (
  `globalNetworkParticipantId` INT(11) NOT NULL COMMENT 'Source NetworkParticipant global parent Id to effectively detect connected participants subset (Union-Find algorithm)',
  `sourceNetworkParticipantId` int(11) NOT NULL,
  `targetNetworkParticipantId` int(11) NOT NULL,
  `module` varchar(70)  NOT NULL,
  `type` enum('customer')  NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `lastModifiedDate` datetime DEFAULT NULL,
  `lastModifiedBy` varchar(35)  DEFAULT NULL,
  KEY `code_idx` (`module`),
  CONSTRAINT FOREIGN KEY (`globalNetworkParticipantId`) REFERENCES `NetworkParticipant` (`Id`),
  CONSTRAINT FOREIGN KEY (`sourceNetworkParticipantId`) REFERENCES `NetworkParticipant` (`Id`),
  CONSTRAINT FOREIGN KEY (`targetNetworkParticipantId`) REFERENCES `NetworkParticipant` (`Id`)
) ENGINE=InnoDB;

/*Table structure for table `Identifier` */

DROP TABLE IF EXISTS `Identifier`;

CREATE TABLE `Identifier` (
  `NetworkParticipantId` int(11) NOT NULL,
  `type` varchar(35) NOT NULL,
  `effectiveFrom` datetime NOT NULL,
  `effectiveUntil` datetime DEFAULT NULL,
  `value` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY `natural_key_idx` (`networkParticipantId`,`type`),
  CONSTRAINT `Identifier_ibfk_1` FOREIGN KEY (`NetworkParticipantId`) REFERENCES `NetworkParticipant` (`Id`)
) ENGINE=InnoDB;

/*Table structure for table `Entitlement` */

DROP TABLE IF EXISTS `Entitlement`;

CREATE TABLE `Entitlement` (
  `networkParticipantId` int(11) NOT NULL,
  `module` varchar(70)  NOT NULL,
  `effectiveStartDt` datetime DEFAULT NULL,
  `effectiveEndDt` datetime DEFAULT NULL,
  `lastModifiedBy` varchar(45)  DEFAULT NULL,
  `lastModifiedDt` varchar(45)  DEFAULT NULL,
  KEY `natural_key_idx` (`networkParticipantId`,`module`)
) ENGINE=InnoDB;

DROP TABLE IF EXISTS `Entitlement`;

/*Table structure for table `Module` */

DROP TABLE IF EXISTS `Module`;

CREATE TABLE `Module` (
  `code` varchar(70) NOT NULL DEFAULT '',
  `description` varchar(256) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`code`),
  UNIQUE KEY `code_UNIQUE` (`code`)
) ENGINE=InnoDB;

/*Table structure for table `NetworkFunction` */

DROP TABLE IF EXISTS `NetworkFunction`;

CREATE TABLE `NetworkFunction` (
  `networkParticipantId` int(11) NOT NULL,
  `functionCode` varchar(35) NOT NULL,
  `active` tinyint(1) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`networkParticipantId`,`functionCode`),
  KEY `networkParticipantId` (`networkParticipantId`),
  CONSTRAINT `NetworkFunction_ibfk_1` FOREIGN KEY (`networkParticipantId`) REFERENCES `NetworkParticipant` (`Id`)
) ENGINE=InnoDB;

/*Table structure for table `NetworkParticipant` */

DROP TABLE IF EXISTS `NetworkParticipant`;

CREATE TABLE `NetworkParticipant` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `globalId` varchar(35) DEFAULT NULL COMMENT 'Customer Service / Sales ID - may be from Salesforce\n',
  `name` varchar(80) DEFAULT NULL COMMENT 'Default Name of Participant.',
  `name1` varchar(35) DEFAULT NULL COMMENT 'Alt Name Segment used for EDI Purposes. ',
  `name2` varchar(35) DEFAULT NULL COMMENT 'Alt Name Segment used for EDI Purposes.',
  `registered` tinyint(1) NOT NULL DEFAULT '0' COMMENT 'Registered Parties have gone through a vetting process. Typically done during Company Registration. \n\n0. - Unregistered\n1 - Registered',
  `globalParentId` int(11) DEFAULT NULL COMMENT 'NetworkParticipant ID of Corporate Head Company. It’s a logical grouping of all companies related. \n\n',
  `status` varchar(35) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `id_idx` (`globalParentId`)
) ENGINE=InnoDB AUTO_INCREMENT=119;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
