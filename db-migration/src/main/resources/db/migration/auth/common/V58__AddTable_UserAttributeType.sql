DROP TABLE IF EXISTS `UserAttributeType`;

CREATE TABLE `UserAttributeType` (
  `code` varchar(70) NOT NULL DEFAULT '',
  `description` varchar(256) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`code`)
) ENGINE=InnoDB;

