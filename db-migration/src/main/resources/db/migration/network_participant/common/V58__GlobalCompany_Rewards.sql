DROP TABLE IF EXISTS `Rewards`;

CREATE TABLE `Rewards` (
    `companyId` varchar(80) NOT NULL,
	`companyName` varchar(128) NOT NULL,
	`volumeSegment` varchar(100),
	`segmentType` varchar(20) NOT NULL,
	`currentTier` varchar(100) NOT NULL,
	`earnedRewards` int(100) NOT NULL,
	`volumeGapForNextTier` int(100),
	`nextTier` varchar(100) NOT NULL,
	`lastCalculatedDate` date NOT NULL,
	`recordType` varchar(100) NOT NULL,
	`markForDelete` tinyint(1) unsigned NOT NULL DEFAULT '0',
	`createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
    `createdBy` varchar(35) DEFAULT NULL,
    `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
    `lastModifiedBy` varchar(35) DEFAULT NULL,
    PRIMARY KEY (`companyId`,`recordType`,`markForDelete`),
	INDEX `companyId` (`companyId`)
) ENGINE=InnoDB;
