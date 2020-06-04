DROP TABLE IF EXISTS CustomLocationIdentifier;
CREATE TABLE `CustomLocationIdentifier` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `unloCode` varchar(35) DEFAULT NULL,
  `countryReferenceId` int(11) DEFAULT NULL,
  `subdivisionReferenceId` int(11) DEFAULT NULL,
  `standardName` varchar(256) DEFAULT NULL,
  `statusCode` varchar(35) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `statusCode` (`statusCode`),
  KEY `countryReferenceId` (`countryReferenceId`),
  KEY `subdivisionReferenceId` (`subdivisionReferenceId`),
  CONSTRAINT `CustomLocationIdentifier_ibfk_1` FOREIGN KEY (`statusCode`) REFERENCES `GeographyStatusCode` (`statusCode`),
  CONSTRAINT `CustomLocationIdentifier_ibfk_2` FOREIGN KEY (`countryReferenceId`) REFERENCES `Country` (`Id`),
  CONSTRAINT `CustomLocationIdentifier_ibfk_3` FOREIGN KEY (`subdivisionReferenceId`) REFERENCES `Subdivision` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4