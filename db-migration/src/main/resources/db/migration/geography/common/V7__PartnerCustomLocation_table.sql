DROP TABLE IF EXISTS PartnerCustomLocation;
CREATE TABLE `PartnerCustomLocation` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `inttraCompanyId` varchar(35) DEFAULT NULL,
  `customLocationIdentifierId` int(11) DEFAULT NULL,
  `statusCode` varchar(35) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `statusCode` (`statusCode`),
  CONSTRAINT `PartnerCustomLocation_ibfk_1` FOREIGN KEY (`customLocationIdentifierId`) REFERENCES `CustomLocationIdentifier` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4