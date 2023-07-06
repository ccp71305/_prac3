
DROP TABLE IF EXISTS `Network`.`GeographyStagingAudit`;
CREATE TABLE `Network`.`GeographyStagingAudit` (
                                                   `id` int(11) NOT NULL AUTO_INCREMENT,
                                                   `auditType` varchar(64) NOT NULL,
                                                   `stagingId` int(11) NULL,
                                                   `importStatus` varchar(64) NOT NULL,
                                                   `importStatusReason` varchar(1000) NULL,
                                                   `action` varchar(64) NULL,
                                                   `masterData` JSON NULL,
                                                   `stagingData` JSON NULL,
                                                   `fileName` varchar(64) NOT NULL,
                                                   `importFileLocation` varchar(256) NULL,
                                                   `processedAt` datetime DEFAULT CURRENT_TIMESTAMP,
                                                   `processedById` varchar(128) NULL,
                                                   `processedByName` varchar(128) NULL,
                                                   PRIMARY KEY (`id`),
                                                   KEY `idx_geo_stg_audit_auditType` (`auditType`),
                                                   KEY `idx_geo_stg_audit_import_status` (`importStatus`),
                                                   KEY `idx_geo_stg_audit_stagingId` (`stagingId`),
                                                   KEY `idx_geo_stg_audit_processedAt` (`processedAt`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;