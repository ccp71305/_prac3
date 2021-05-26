DROP TABLE IF EXISTS `Rewards`;

CREATE TABLE `Rewards` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `globalCompanyId` varchar(80) NOT NULL UNIQUE,
	`globalCompanyName` varchar(80) NOT NULL UNIQUE,
	`volumeSegment` varchar(100),
	`segmentType` varchar(20) NOT NULL,
	`confCC` int(100) NOT NULL,
	`currentTier` varchar(100) NOT NULL,
	`volumeGapForNextTier` int(100),
	`nextTier` varchar(100) NOT NULL,
	`benifitsLink` varchar(255) NOT NULL,
	`lastCalculatedDate` date NOT NULL,
	`createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
    `createdBy` varchar(35) DEFAULT NULL,
    `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
    `lastModifiedBy` varchar(35) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB;
