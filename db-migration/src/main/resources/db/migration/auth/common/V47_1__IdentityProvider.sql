/* Table structure for IdentityProvider*/
DROP TABLE IF EXISTS `IdentityProvider`;

CREATE TABLE `IdentityProvider` (
  `providerId` int(11) NOT NULL AUTO_INCREMENT,
  `providerName` varchar(70) NOT NULL,
  `entityId` varchar(512) NOT NULL,
  `lastModifiedBy` varchar(45) DEFAULT NULL,
  `lastModifiedDt` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`providerId`)
) ENGINE=InnoDB;
