-- Network.CarrierConnection_LOAFile

DROP TABLE IF EXISTS `Network`.`CarrierConnection_LOAFile`;

CREATE TABLE `Network`.`CarrierConnection_LOAFile` (
                                                       `id` int(11) NOT NULL AUTO_INCREMENT,
                                                       `file` MEDIUMBLOB NOT NULL,
                                                       `fileName` varchar(128) NOT NULL,
                                                       `fileSize` decimal(7,2) NOT NULL,
                                                       `createdBy` varchar(64) DEFAULT NULL,
                                                       `createdDt` datetime DEFAULT CURRENT_TIMESTAMP,
                                                       `lastModifiedBy` varchar(64) DEFAULT NULL,
                                                       `lastModifiedDt` datetime DEFAULT CURRENT_TIMESTAMP,
                                                       PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;