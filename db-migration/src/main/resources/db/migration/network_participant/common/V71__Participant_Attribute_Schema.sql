
-- Network.ParticipantAttributes definition

DROP TABLE IF EXISTS Network.`ParticipantAttributes`;
CREATE TABLE Network.`ParticipantAttributes` (
                                         `id` int(11) NOT NULL AUTO_INCREMENT,
                                         `networkParticipantId` int(11) NOT NULL,
                                         `name` varchar(128) NOT NULL,
                                         `value` varchar(256) DEFAULT NULL,
                                         `active` bit(1) DEFAULT b'1',
                                         `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                         `createdBy` varchar(128) DEFAULT NULL,
                                         `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                         `lastModifiedBy` varchar(128) DEFAULT NULL,
                                         PRIMARY KEY (`id`),
                                         KEY `networkParticipantId` (`networkParticipantId`),
                                         KEY `attributename` (`name`),
                                         CONSTRAINT `ParticipantAttributes_ibfk_1` FOREIGN KEY (`networkParticipantId`) REFERENCES `NetworkParticipant` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
