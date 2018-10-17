
CREATE TABLE IF NOT EXISTS `SharedLoginPreferences` (
	`userId` INT NOT NULL,
 	`userInfoPreference` boolean NOT NULL,
	`companyInfoPreference` boolean NOT NULL,
	`inttraEntitlementPreference` boolean NOT NULL,
	`lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdDate` datetime NOT NULL,
  FOREIGN KEY (`userId`) REFERENCES `User` (`userId`)
) ENGINE=InnoDB;