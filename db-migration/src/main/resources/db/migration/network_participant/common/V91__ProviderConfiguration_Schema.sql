-- Network.ProviderConfiguration

DROP TABLE IF EXISTS Network.ProviderConfiguration;

CREATE TABLE `Network`.`ProviderConfiguration` (
                                                   `Id` int(11) NOT NULL AUTO_INCREMENT,
                                                   `networkParticipantId` int(11) NOT NULL,
                                                   `providerType` varchar(128) NOT NULL,
                                                   `attributeType` varchar(128) NOT NULL,
                                                   `attributeName` varchar(128) NOT NULL,
                                                   `attributeValue` varchar(512) NOT NULL,
                                                   `multivalued` tinyint(1) DEFAULT NULL,
                                                   `active` tinyint(1) DEFAULT NULL,
                                                   `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                   `createdBy` varchar(35) DEFAULT NULL,
                                                   `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                   `lastModifiedBy` varchar(35) DEFAULT NULL,
                                                   PRIMARY KEY (`Id`),
                                                   KEY `idx_networkParticipantId` (`networkParticipantId`),
                                                   KEY `idx_providerType` (`providerType`),
                                                   CONSTRAINT `Provider_Configuration_ibfk_1` FOREIGN KEY (`networkParticipantId`) REFERENCES `NetworkParticipant` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;