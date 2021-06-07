CREATE TABLE `RewardTierRanges` (
	`level` varchar(80) NOT NULL,
	`tier` varchar(80) NOT NULL,
	`min` int(100) NOT NULL,
	`max` int(100) NOT NULL,
	`url` varchar(500) NOT NULL,
	`createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
    `createdBy` varchar(35) DEFAULT NULL,
    `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
    `lastModifiedBy` varchar(35) DEFAULT NULL,
	PRIMARY KEY (`level`,`tier`)
) ENGINE=InnoDB;	

INSERT INTO RewardTierRanges (level, tier, min, max, url) VALUES ('Level 1', 'Silver', 1, 99, 'https://pages.e2open.com/INTTRA-Advantage-Loyalty-Rewards.html');
INSERT INTO RewardTierRanges (level, tier, min, max, url) VALUES ('Level 2', 'Silver', 1000, 9999, 'https://pages.e2open.com/INTTRA-Advantage-Loyalty-Rewards.html');
INSERT INTO RewardTierRanges (level, tier, min, max, url) VALUES ('Level 3', 'Silver', 70000, 299999, 'https://pages.e2open.com/INTTRA-Advantage-Loyalty-Rewards.html');
INSERT INTO RewardTierRanges (level, tier, min, max, url) VALUES ('Level 1', 'Gold', 100, 599, 'https://pages.e2open.com/INTTRA-Advantage-Loyalty-Rewards.html');
INSERT INTO RewardTierRanges (level, tier, min, max, url) VALUES ('Level 2', 'Gold', 10000, 29999, 'https://pages.e2open.com/INTTRA-Advantage-Loyalty-Rewards.html');
INSERT INTO RewardTierRanges (level, tier, min, max, url) VALUES ('Level 3', 'Gold', 300000, 699999, 'https://pages.e2open.com/INTTRA-Advantage-Loyalty-Rewards.html');
INSERT INTO RewardTierRanges (level, tier, min, max, url) VALUES ('Level 1', 'Platinum', 600, 999, 'https://pages.e2open.com/INTTRA-Advantage-Loyalty-Rewards.html');
INSERT INTO RewardTierRanges (level, tier, min, max, url) VALUES ('Level 2', 'Platinum', 30000, 69999, 'https://pages.e2open.com/INTTRA-Advantage-Loyalty-Rewards.html');
INSERT INTO RewardTierRanges (level, tier, min, max, url) VALUES ('Level 3', 'Platinum', 700000, 4999999, 'https://pages.e2open.com/INTTRA-Advantage-Loyalty-Rewards.html');
