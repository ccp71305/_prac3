CREATE TABLE IF NOT EXISTS `LocationIdentifierAssociation` (
  `locationReferenceId` int(11) DEFAULT NULL,
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `type` varchar(35) DEFAULT NULL,
  `value` varchar(35) DEFAULT NULL,
  `active` tinyint(1) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `locationReferenceId` (`locationReferenceId`),
  KEY `type` (`type`),
  KEY `value` (`value`),
  CONSTRAINT `LocationIdentifierAssociation_ibfk_1` FOREIGN KEY (`locationReferenceId`) REFERENCES `Location` (`Id`),
  CONSTRAINT `LocationIdentifierAssociation_ibfk_2` FOREIGN KEY (`type`) REFERENCES `LocationIdentifierType` (`locationIdentifierType`)
) ENGINE=InnoDB AUTO_INCREMENT=1286308 DEFAULT CHARSET=utf8mb4


