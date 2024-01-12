DROP TABLE IF EXISTS Network.`AuditTrail`;
CREATE TABLE Network.`AuditTrail` (
                                      `id` int(11) NOT NULL AUTO_INCREMENT,
                                      `entityType` varchar(128) NOT NULL,
                                      `entityClassName` varchar(128) NOT NULL,
                                      `displayName` varchar(128) NOT NULL,
                                      `entityId` varchar(64) NOT NULL,
                                      `previousEntity` json NOT NULL,
                                      `attributeName` varchar(128) NOT NULL,
                                      `previousValue` varchar(512) DEFAULT NULL,
                                      `newValue` varchar(512) DEFAULT NULL,
                                      `createdById` varchar(64) NOT NULL,
                                      `createdByName` varchar(128) DEFAULT NULL,
                                      `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                      PRIMARY KEY (`id`),
                                      KEY `idx_entityType` (`entityType`),
                                      KEY `idx_entityId` (`entityId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;