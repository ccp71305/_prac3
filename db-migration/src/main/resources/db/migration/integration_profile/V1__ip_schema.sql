/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `Context` */

DROP TABLE IF EXISTS `Context`;

CREATE TABLE `Context` (
  `code` varchar(70) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '',
  `moduleCode` varchar(70) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(256) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`code`),
  KEY `moduleCode` (`moduleCode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4_unicode_ci COLLATE=utf8mb4_unicode_ci;

/*Table structure for table `Format` */

DROP TABLE IF EXISTS `Format`;

CREATE TABLE `Format` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `code` varchar(70) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `format` varchar(70) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `directionCode` varchar(70) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `envelopeCode` varchar(70) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `contextCode` varchar(70) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(256) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `inttraVersion` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `envelopeVersion` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `grouped` tinyint(1) DEFAULT NULL,
  `active` tinyint(1) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `contextCode` (`contextCode`),
  CONSTRAINT `Format_ibfk_1` FOREIGN KEY (`contextCode`) REFERENCES `Context` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=121 DEFAULT CHARSET=utf8mb4_unicode_ci COLLATE=utf8mb4_unicode_ci;

/*Table structure for table `IntegrationProfile` */

DROP TABLE IF EXISTS `IntegrationProfile`;

CREATE TABLE `IntegrationProfile` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `networkParticipantId` int(11) DEFAULT NULL,
  `name` varchar(256) DEFAULT NULL,
  `integrationProtocolCode` varchar(70) DEFAULT NULL,
  `status` varchar(35) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `networkParticipantId` (`networkParticipantId`),
  KEY `integrationProtocolCode` (`integrationProtocolCode`),
  CONSTRAINT `IntegrationProfile_ibfk_1` FOREIGN KEY (`networkParticipantId`) REFERENCES `NetworkParticipant` (`Id`),
  CONSTRAINT `IntegrationProfile_ibfk_2` FOREIGN KEY (`integrationProtocolCode`) REFERENCES `IntegrationProtocol` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=72 DEFAULT CHARSET=utf8mb4_unicode_ci;

/*Table structure for table `IntegrationProfileAttribute` */

DROP TABLE IF EXISTS `IntegrationProfileAttribute`;

CREATE TABLE `IntegrationProfileAttribute` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `integrationProfileId` int(11) DEFAULT NULL,
  `integrationProfileAttrTypeCode` varchar(70) DEFAULT NULL,
  `value` varchar(256) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `integrationProfileId` (`integrationProfileId`),
  KEY `integrationProfileAttrTypeCode` (`integrationProfileAttrTypeCode`),
  CONSTRAINT `IntegrationProfileAttribute_ibfk_1` FOREIGN KEY (`integrationProfileId`) REFERENCES `IntegrationProfile` (`Id`),
  CONSTRAINT `IntegrationProfileAttribute_ibfk_2` FOREIGN KEY (`integrationProfileAttrTypeCode`) REFERENCES `IntegrationProfileAttributeType` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=107 DEFAULT CHARSET=utf8mb4_unicode_ci;

/*Table structure for table `IntegrationProfileAttributeType` */

DROP TABLE IF EXISTS `IntegrationProfileAttributeType`;

CREATE TABLE `IntegrationProfileAttributeType` (
  `code` varchar(70) NOT NULL DEFAULT '',
  `integrationProtocolCode` varchar(70) DEFAULT NULL,
  `description` varchar(256) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`code`),
  KEY `integrationProtocolCode` (`integrationProtocolCode`),
  CONSTRAINT `IntegrationProfileAttributeType_ibfk_1` FOREIGN KEY (`integrationProtocolCode`) REFERENCES `IntegrationProtocol` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4_unicode_ci;

/*Table structure for table `IntegrationProfileFormat` */

DROP TABLE IF EXISTS `IntegrationProfileFormat`;

CREATE TABLE `IntegrationProfileFormat` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `integrationProfileId` int(11) DEFAULT NULL,
  `formatId` int(11) DEFAULT NULL,
  `transformerName` varchar(512) DEFAULT NULL,
  `active` tinyint(1) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `integrationProfileId` (`integrationProfileId`),
  KEY `formatId` (`formatId`),
  CONSTRAINT `IntegrationProfileFormat_ibfk_1` FOREIGN KEY (`integrationProfileId`) REFERENCES `IntegrationProfile` (`Id`),
  CONSTRAINT `IntegrationProfileFormat_ibfk_2` FOREIGN KEY (`formatId`) REFERENCES `Format` (`Id`)
) ENGINE=InnoDB AUTO_INCREMENT=61 DEFAULT CHARSET=utf8mb4_unicode_ci;

/*Table structure for table `IntegrationProfileFormatAttribute` */

DROP TABLE IF EXISTS `IntegrationProfileFormatAttribute`;

CREATE TABLE `IntegrationProfileFormatAttribute` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `integrationProfileFormatId` int(11) DEFAULT NULL,
  `integrationProfileFormatAttrTypeCode` varchar(70) DEFAULT NULL,
  `value` varchar(256) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `integrationProfileFormatId` (`integrationProfileFormatId`),
  KEY `integrationProfileFormatAttrTypeCode` (`integrationProfileFormatAttrTypeCode`),
  CONSTRAINT `IntegrationProfileFormatAttribute_ibfk_1` FOREIGN KEY (`integrationProfileFormatId`) REFERENCES `IntegrationProfileFormat` (`Id`),
  CONSTRAINT `IntegrationProfileFormatAttribute_ibfk_2` FOREIGN KEY (`integrationProfileFormatAttrTypeCode`) REFERENCES `IntegrationProfileFormatAttrType` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=65 DEFAULT CHARSET=utf8mb4_unicode_ci;

/*Table structure for table `IntegrationProfileFormatAttrType` */

DROP TABLE IF EXISTS `IntegrationProfileFormatAttrType`;

CREATE TABLE `IntegrationProfileFormatAttrType` (
  `code` varchar(70) NOT NULL DEFAULT '',
  `envelopeCode` varchar(70) DEFAULT NULL,
  `description` varchar(256) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4_unicode_ci;

/*Table structure for table `IntegrationProtocol` */

DROP TABLE IF EXISTS `IntegrationProtocol`;

CREATE TABLE `IntegrationProtocol` (
  `code` varchar(70) NOT NULL DEFAULT '',
  `transportCode` varchar(70) DEFAULT NULL,
  `description` varchar(256) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4_unicode_ci;

/*Table structure for table `Module` */

DROP TABLE IF EXISTS `Module`;

CREATE TABLE `Module` (
  `code` varchar(70) NOT NULL DEFAULT '',
  `description` varchar(256) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`code`),
  UNIQUE KEY `code_UNIQUE` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4_unicode_ci;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
