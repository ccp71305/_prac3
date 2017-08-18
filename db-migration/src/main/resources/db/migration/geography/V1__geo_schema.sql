/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `Country` */

DROP TABLE IF EXISTS `Country`;

CREATE TABLE `Country` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `standardName` varchar(70) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `latitude` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `longitude` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `statusCode` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `statusDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `statusBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `statusCode` (`statusCode`)
) ENGINE=InnoDB AUTO_INCREMENT=1774 DEFAULT CHARSET=utf8mb4_unicode_ci COLLATE=utf8mb4_unicode_ci;

/*Table structure for table `CountryAKA` */

DROP TABLE IF EXISTS `CountryAKA`;

CREATE TABLE `CountryAKA` (
  `countryReferenceId` int(11) DEFAULT NULL,
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `alternativeName` varchar(70) DEFAULT NULL,
  `active` tinyint(1) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `countryReferenceId` (`countryReferenceId`),
  CONSTRAINT `CountryAKA_ibfk_1` FOREIGN KEY (`countryReferenceId`) REFERENCES `Country` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

/*Table structure for table `CountryIdentifier` */

DROP TABLE IF EXISTS `CountryIdentifier`;

CREATE TABLE `CountryIdentifier` (
  `countryReferenceId` int(11) DEFAULT NULL,
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `type` varchar(35) DEFAULT NULL,
  `value` varchar(35) DEFAULT NULL,
  `effectiveFrom` datetime DEFAULT NULL,
  `effectiveUntil` datetime DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `countryReferenceId` (`countryReferenceId`),
  KEY `type` (`type`),
  CONSTRAINT `CountryIdentifier_ibfk_1` FOREIGN KEY (`countryReferenceId`) REFERENCES `Country` (`Id`),
  CONSTRAINT `CountryIdentifier_ibfk_2` FOREIGN KEY (`type`) REFERENCES `CountryIdentifierType` (`countryIdentifierType`)
) ENGINE=InnoDB AUTO_INCREMENT=5284 DEFAULT CHARSET=latin1;

/*Table structure for table `CountryIdentifierType` */

DROP TABLE IF EXISTS `CountryIdentifierType`;

CREATE TABLE `CountryIdentifierType` (
  `countryIdentifierType` varchar(35) NOT NULL DEFAULT '',
  `countryIdentifierTypeDef` varchar(256) DEFAULT NULL,
  `active` tinyint(1) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`countryIdentifierType`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

/*Table structure for table `GeographyStatusCode` */

DROP TABLE IF EXISTS `GeographyStatusCode`;

CREATE TABLE `GeographyStatusCode` (
  `statusCode` varchar(35) NOT NULL DEFAULT '',
  `statusCodeDef` varchar(256) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`statusCode`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

/*Table structure for table `Identifier` */

DROP TABLE IF EXISTS `Identifier`;

CREATE TABLE `Identifier` (
  `NetworkParticipantId` int(11) DEFAULT NULL,
  `type` varchar(35) NOT NULL,
  `effectiveFrom` datetime NOT NULL,
  `effectiveUntil` datetime DEFAULT NULL,
  `value` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  KEY `NetworkParticipantId` (`NetworkParticipantId`),
  CONSTRAINT `Identifier_ibfk_1` FOREIGN KEY (`NetworkParticipantId`) REFERENCES `NetworkParticipant` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

/*Table structure for table `Location` */

DROP TABLE IF EXISTS `Location`;

CREATE TABLE `Location` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `countryReferenceId` int(11) DEFAULT NULL,
  `subdivisionReferenceId` int(11) DEFAULT NULL,
  `standardName` varchar(256) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `latitude` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `longitude` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `statusCode` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `statusDate` datetime DEFAULT NULL,
  `statusBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `statusCode` (`statusCode`),
  KEY `countryReferenceId` (`countryReferenceId`),
  KEY `subdivisionReferenceId` (`subdivisionReferenceId`)
) ENGINE=InnoDB AUTO_INCREMENT=312826 DEFAULT CHARSET=utf8mb4_unicode_ci COLLATE=utf8mb4_unicode_ci;

/*Table structure for table `LocationAKA` */

DROP TABLE IF EXISTS `LocationAKA`;

CREATE TABLE `LocationAKA` (
  `locationReferenceId` int(11) DEFAULT NULL,
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `alternativeName` varchar(256) DEFAULT NULL,
  `active` tinyint(1) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `locationReferenceId` (`locationReferenceId`),
  CONSTRAINT `LocationAKA_ibfk_1` FOREIGN KEY (`locationReferenceId`) REFERENCES `Location` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

/*Table structure for table `LocationFunction` */

DROP TABLE IF EXISTS `LocationFunction`;

CREATE TABLE `LocationFunction` (
  `locationReferenceId` int(11) DEFAULT NULL,
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `functionCode` varchar(35) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  `active` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `locationReferenceId` (`locationReferenceId`),
  CONSTRAINT `LocationFunction_ibfk_1` FOREIGN KEY (`locationReferenceId`) REFERENCES `Location` (`Id`)
) ENGINE=InnoDB AUTO_INCREMENT=402583 DEFAULT CHARSET=latin1;

/*Table structure for table `LocationIdentifier` */

DROP TABLE IF EXISTS `LocationIdentifier`;

CREATE TABLE `LocationIdentifier` (
  `locationReferenceId` int(11) DEFAULT NULL,
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `type` varchar(35) DEFAULT NULL,
  `value` varchar(35) DEFAULT NULL,
  `effectiveFrom` datetime DEFAULT NULL,
  `effectiveUntil` datetime DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `locationReferenceId` (`locationReferenceId`),
  KEY `type` (`type`),
  KEY `value` (`value`),
  CONSTRAINT `LocationIdentifier_ibfk_1` FOREIGN KEY (`locationReferenceId`) REFERENCES `Location` (`Id`),
  CONSTRAINT `LocationIdentifier_ibfk_2` FOREIGN KEY (`type`) REFERENCES `LocationIdentifierType` (`locationIdentifierType`)
) ENGINE=InnoDB AUTO_INCREMENT=1286305 DEFAULT CHARSET=latin1;

/*Table structure for table `LocationIdentifierType` */

DROP TABLE IF EXISTS `LocationIdentifierType`;

CREATE TABLE `LocationIdentifierType` (
  `locationIdentifierType` varchar(35) NOT NULL DEFAULT '',
  `locationIdentifierTypeDef` varchar(256) DEFAULT NULL,
  `active` tinyint(1) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`locationIdentifierType`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

/*Table structure for table `Subdivision` */

DROP TABLE IF EXISTS `Subdivision`;

CREATE TABLE `Subdivision` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `countryReferenceId` int(11) DEFAULT NULL,
  `standardName` varchar(70) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `latitude` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `longitude` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `statusCode` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `statusDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `statusBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `statusCode` (`statusCode`),
  KEY `countryReferenceId` (`countryReferenceId`)
) ENGINE=InnoDB AUTO_INCREMENT=32958 DEFAULT CHARSET=utf8mb4_unicode_ci COLLATE=utf8mb4_unicode_ci;

/*Table structure for table `SubdivisionAKA` */

DROP TABLE IF EXISTS `SubdivisionAKA`;

CREATE TABLE `SubdivisionAKA` (
  `subdivisionReferenceId` int(11) DEFAULT NULL,
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `alternativeName` varchar(70) DEFAULT NULL,
  `active` tinyint(1) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `subdivisionReferenceId` (`subdivisionReferenceId`),
  CONSTRAINT `SubdivisionAKA_ibfk_1` FOREIGN KEY (`subdivisionReferenceId`) REFERENCES `Subdivision` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

/*Table structure for table `SubdivisionIdentifier` */

DROP TABLE IF EXISTS `SubdivisionIdentifier`;

CREATE TABLE `SubdivisionIdentifier` (
  `subdivisionReferenceId` int(11) DEFAULT NULL,
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `type` varchar(35) DEFAULT NULL,
  `value` varchar(35) DEFAULT NULL,
  `effectiveFrom` datetime DEFAULT NULL,
  `effectiveUntil` datetime DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `subdivisionReferenceId` (`subdivisionReferenceId`),
  KEY `type` (`type`),
  CONSTRAINT `SubdivisionIdentifier_ibfk_1` FOREIGN KEY (`subdivisionReferenceId`) REFERENCES `Subdivision` (`Id`),
  CONSTRAINT `SubdivisionIdentifier_ibfk_2` FOREIGN KEY (`type`) REFERENCES `SubdivisionIdentifierType` (`subdivisionIdentifierType`)
) ENGINE=InnoDB AUTO_INCREMENT=32955 DEFAULT CHARSET=latin1;

/*Table structure for table `SubdivisionIdentifierType` */

DROP TABLE IF EXISTS `SubdivisionIdentifierType`;

CREATE TABLE `SubdivisionIdentifierType` (
  `subdivisionIdentifierType` varchar(35) NOT NULL DEFAULT '',
  `subdivisionIdentifierTypeDef` varchar(256) DEFAULT NULL,
  `active` tinyint(1) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`subdivisionIdentifierType`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
