DROP TABLE IF EXISTS `Network`.`GeographyFileDetails`;

CREATE TABLE `Network`.`GeographyFileDetails`(
                                                 `fileId` int(11) NOT NULL AUTO_INCREMENT,
                                                 `fileName` varchar(256) NOT NULL,
                                                 `fileDisplayName` varchar(256) NULL,
                                                 `fileS3Path` varchar(512) NULL,
                                                 `importUser` varchar(128) NULL,
                                                 `importDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                 `status` varchar(64) NOT NULL,
                                                 PRIMARY KEY (`fileId`),
                                                 KEY `idx_geo_stg_file_name` (`fileName`),
                                                 KEY `idx_geo_stg_file_diaplay_name` (`fileDisplayName`),
                                                 KEY `idx_geo_stg_file_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


ALTER TABLE `Network`.`GeographyStagingDetail`
ADD COLUMN `fileId` int(11) NOT NULL,
ADD COLUMN `comment1` varchar(512) NULL,
ADD COLUMN `comment2` varchar(512) NULL,
ADD COLUMN `comment3` varchar(512) NULL,
ADD COLUMN `comment4` varchar(512) NULL,
ADD COLUMN `comment5` varchar(512) NULL,
ADD CONSTRAINT `FK_GeographyFileDetails_FileId` FOREIGN KEY (`fileId`) REFERENCES `Network`.`GeographyFileDetails` (`fileId`),
ADD KEY `idx_geo_stg_file_Id` (`fileId`);
