CREATE TABLE IF NOT EXISTS `CustomLocation` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `unlocCode` varchar(35) DEFAULT NULL,
  `countryReferenceId` int(11) DEFAULT NULL,
  `subdivisionReferenceId` int(11) DEFAULT NULL,
  `standardName` varchar(256) DEFAULT NULL,
  `statusCode` varchar(35) NOT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `statusCode` (`statusCode`),
  KEY `countryReferenceId` (`countryReferenceId`),
  KEY `subdivisionReferenceId` (`subdivisionReferenceId`),
  CONSTRAINT `FK_CustomLocation_StatusCode` FOREIGN KEY (`statusCode`) REFERENCES `GeographyStatusCode` (`statusCode`),
  CONSTRAINT `FK_CustomLocation_CountryReferenceId` FOREIGN KEY (`countryReferenceId`) REFERENCES `Country` (`Id`),
  CONSTRAINT `FK_CustomLocation_SubdivisionReferenceId` FOREIGN KEY (`subdivisionReferenceId`) REFERENCES `Subdivision` (`Id`)
) ENGINE=InnoDB;


/* Indexes */
CREATE INDEX idx_unloccode ON CustomLocation(unlocCode);
CREATE INDEX idx_countryReferenceId ON CustomLocation(countryReferenceId);
CREATE INDEX idx_subdivisionReferenceId ON CustomLocation(subdivisionReferenceId);
CREATE INDEX idx_statusCode ON CustomLocation(statusCode);


CREATE TABLE IF NOT EXISTS `PartnerCustomLocation` (
 `Id` int(11) NOT NULL AUTO_INCREMENT,
 `inttraCompanyId` varchar(35) NOT NULL,
 `customLocationId` int(11) NOT NULL,
 `statusCode` varchar(35) NOT NULL,
 `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
 `createdBy` varchar(35) DEFAULT NULL,
 `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
 `lastModifiedBy` varchar(35) DEFAULT NULL,
 PRIMARY KEY (`Id`),
 KEY `statusCode` (`statusCode`),
 KEY `customLocationId` (`customLocationId`),
 CONSTRAINT `PartnerCustomLocation_ibfk_1` FOREIGN KEY (`customLocationId`) REFERENCES `CustomLocation` (`Id`)
) ENGINE=InnoDB;

/* Indexes */
CREATE INDEX idx_inttraCompanyId ON PartnerCustomLocation(inttraCompanyId);
CREATE INDEX idx_customLocationId ON PartnerCustomLocation(customLocationId);
CREATE INDEX idx_statusCode ON PartnerCustomLocation(statusCode);
