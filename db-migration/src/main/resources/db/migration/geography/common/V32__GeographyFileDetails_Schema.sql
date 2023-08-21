DROP TABLE IF EXISTS `Network`.`GeographyStagingDetail_Attributes`;
DROP TABLE IF EXISTS `Network`.`GeographyStagingDetail`;
DROP TABLE IF EXISTS `Network`.`GeographyFileDetails`;

CREATE TABLE `Network`.`GeographyFileDetails`(
                                                 `fileId` int(11) NOT NULL AUTO_INCREMENT,
                                                 `fileName` varchar(256) NOT NULL,
                                                 `fileDisplayName` varchar(256) NULL,
                                                 `fileS3Path` varchar(500) NULL,
                                                 `importUser` varchar(128) NULL,
                                                 `importDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                 `status` varchar(64) NOT NULL,
                                                 PRIMARY KEY (`fileId`),
                                                 KEY `idx_geo_stg_file_name` (`fileName`),
                                                 KEY `idx_geo_stg_file_diaplay_name` (`fileDisplayName`),
                                                 KEY `idx_geo_stg_file_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `Network`.`GeographyStagingDetail` (
                                                    `id` int(11) NOT NULL AUTO_INCREMENT,
                                                    `geographyType` varchar(64) NOT NULL,
                                                    `standardName` varchar(256) NOT NULL,
                                                    `importStatus` varchar(64) NOT NULL,
                                                    `importStatusReason` varchar(256) NULL,
                                                    `countryId` int(11) NULL,
                                                    `subdivisionId` int(11) NULL,
                                                    `locationId` int(11) NULL,
                                                    `geographyActionType` varchar(64) NOT NULL,
                                                    `importFileLocation` varchar(256) NOT NULL,
                                                    `fileName` varchar(128) NOT NULL,
                                                    `fileId` int(11) NOT NULL,
                                                    `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                    `createdBy` varchar(128) NULL,
                                                    `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                    `lastModifiedBy` varchar(128) NULL,
                                                    `comment1` varchar(256) NULL,
                                                    `comment2` varchar(256) NULL,
                                                    `comment3` varchar(256) NULL,
                                                    `comment4` varchar(256) NULL,
                                                    `comment5` varchar(256) NULL,
                                                    PRIMARY KEY (`id`),
                                                    CONSTRAINT `FK_GeographyFileDetails_FileId` FOREIGN KEY (`fileId`) REFERENCES `Network`.`GeographyFileDetails` (`fileId`),
                                                    KEY `idx_geo_stg_geographyType` (`geographyType`),
                                                    KEY `idx_geo_stg_import_status` (`importStatus`),
                                                    KEY `idx_geo_stg_cntry_id` (`countryId`),
                                                    KEY `idx_geo_stg_suvdiv_id` (`subdivisionId`),
                                                    KEY `idx_geo_stg_loc_id` (`locationId`),
                                                    KEY `idx_geo_stg_action_type` (`geographyActionType`),
                                                    KEY `idx_geo_stg_file_name` (`fileName`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE `Network`.`GeographyStagingDetail_Attributes` (
                                                               `id` int(11) NOT NULL AUTO_INCREMENT,
                                                               `stagingId` int(11) NOT NULL,
                                                               `attribute_type` varchar(64) NOT NULL,
                                                               `attribute_value`varchar(128) NOT NULL,
                                                               PRIMARY KEY (`id`),
                                                               CONSTRAINT `geo_staging_detail_id` FOREIGN KEY (`stagingId`) REFERENCES `Network`.`GeographyStagingDetail` (`id`),
                                                               KEY `idx_geo_stg_attr_stagingId` (`stagingId`)
)  ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;