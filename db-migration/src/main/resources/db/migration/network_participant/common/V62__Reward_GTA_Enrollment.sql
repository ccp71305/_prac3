DROP TABLE IF EXISTS `RewardGTAEnrollment`;

CREATE TABLE `RewardGTAEnrollment` (
	`enrollmentId` int(11) NOT NULL AUTO_INCREMENT,
	`companyId` varchar(80) NOT NULL,
	`recordType` varchar(100) NOT NULL,
	`enrolledEmailAddress` varchar(256) NOT NULL,
	`createdDate` datetime NOT NULL,
    `createdBy` varchar(35) DEFAULT NULL,
    `lastModifiedDate` datetime NOT NULL,
    `lastModifiedBy` varchar(35) DEFAULT NULL,
	PRIMARY KEY (`enrollmentId`)
) ENGINE=InnoDB AUTO_INCREMENT=100;

CREATE INDEX idx_Reward_GTA_Enrol_companyId ON RewardGTAEnrollment(companyId);

CREATE INDEX idx_Reward_GTA_Enrol_recordType ON RewardGTAEnrollment(recordType);

