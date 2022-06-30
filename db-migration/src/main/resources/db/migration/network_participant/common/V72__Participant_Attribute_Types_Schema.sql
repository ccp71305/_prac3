--Network.`ParticipantAttributeTypes`

DROP TABLE IF EXISTS Network.`ParticipantAttributeTypes`;
CREATE TABLE Network.`ParticipantAttributeTypes` (
                                                     `id` int(11) NOT NULL AUTO_INCREMENT,
                                                     `attributeType` varchar(128) NOT NULL,
                                                     `description` varchar(512) DEFAULT NULL,
                                                     `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                     `createdBy` varchar(128) DEFAULT NULL,
                                                     `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                     `lastModifiedBy` varchar(128) DEFAULT NULL,
                                                     PRIMARY KEY (`id`),
                                                     KEY `attributeType` (`attributeType`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Add FK Constraint to Network.`ParticipantAttributes`
ALTER TABLE Network.`ParticipantAttributes` ADD CONSTRAINT `ParticipantAttributes_ibfk_att_type` FOREIGN KEY (`name`)
    REFERENCES Network.`ParticipantAttributeTypes`(`attributeType`);


INSERT INTO Network.`ParticipantAttributeTypes` (attributeType, description, createdDate, createdBy, lastModifiedDate, lastModifiedBy) VALUES('REGISTERED_PAYMENT_PROVIDER', 'Company is registered with this payment provider', CURRENT_TIMESTAMP, 'ADMIN', CURRENT_TIMESTAMP, 'ADMIN');