DROP TABLE IF EXISTS `UserAttribute`;

CREATE TABLE `UserAttribute` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `userId` int(11) DEFAULT NULL,
  `legacyUser` tinyint(1) DEFAULT '0',
  `attributeTypeCode` varchar(70) NOT NULL,
  `value` varchar(256) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `userId` (`userId`),
  UNIQUE KEY `UNQ_UserId_LegUser_AttrCode` (`userId`,`legacyUser`,`attributeTypeCode`),
  CONSTRAINT `UserId_fk_1` FOREIGN KEY (`userId`) REFERENCES `User` (`userId`),
  CONSTRAINT `AttributeTypeCode_fk_1` FOREIGN KEY (`attributeTypeCode`) REFERENCES `UserAttributeType` (`code`)
) ENGINE=InnoDB;