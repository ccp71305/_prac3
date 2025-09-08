-- ION-13078_EORI_TABLE_CREATION

DROP TABLE IF EXISTS `EoriNumber`;

CREATE TABLE `EoriNumber` (
                              `eoriNumber` varchar(35) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
                              `valid` tinyint(1) NOT NULL,
                              `message` varchar(512) DEFAULT NULL,
                              `expirationDate` timestamp NOT NULL,
                              `createdDate` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
                              `lastModifiedBy` varchar(50) NOT NULL DEFAULT 'system',
                              PRIMARY KEY (`eoriNumber`)
) ENGINE=InnoDB;