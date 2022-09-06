
-- Network.ConnectionRules

CREATE TABLE IF NOT EXISTS `ConnectionRule` (
    `id` varchar(256) NOT NULL,
    `networkParticipantId` INT(11) NOT NULL,
    `ruleName` varchar(128) NOT NULL,
    `sendNotificationForNewRequests` BIT DEFAULT 0,
    `notificationEmailAddresses` varchar(512) NULL,
    `auditTrailId` varchar(64) NOT NULL,
    `active` BIT DEFAULT 1,
    `createdDate` DateTime DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `IDX_CR_NP_ID` (`networkParticipantId`),
    CONSTRAINT `ConnectionRule_NpId_ibfk` FOREIGN KEY (`networkParticipantId`) REFERENCES `NetworkParticipant` (`Id`)
    ) ENGINE=InnoDB;

-- Network.ConnectionRules_Country

CREATE TABLE IF NOT EXISTS `ConnectionRule_Country` (
    `id` int (11) NOT NULL AUTO_INCREMENT,
    `connectionRule_id` varchar(64) NOT NULL,
    `countryId` int (11) NOT NULL,
    `name` varchar(256) NOT NULL,
    `isoAlpha2code` varchar(2) NOT NULL,
    `createdDate` DateTime DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `IDX_CR_CNTRY_COUNTRY_ID` (`countryId`),
    INDEX `IDX_CR_CNTRY_CONN_RULE_ID`(`connectionRule_id`),
    CONSTRAINT `CR_COUNTRY_IBFK` FOREIGN KEY (`countryId`) REFERENCES `Country` (`Id`),
    CONSTRAINT `CR_COUNTRY_CR_IBFX` FOREIGN KEY (`connectionRule_id`) REFERENCES `ConnectionRule` (`id`)
    ) ENGINE=InnoDB;

-- Network.ConnectionRules_DataField

CREATE TABLE IF NOT EXISTS `ConnectionRule_DataField` (
    `id` int (11) NOT NULL AUTO_INCREMENT,
    `connectionRule_id` varchar(64) NOT NULL,
    `fieldName` varchar(128) NOT NULL,
    `displayName` varchar(256) NOT NULL,
    `fieldType` varchar(64) NOT NULL,
    `validationRegex` varchar(256) NULL,
    `errorText` varchar(512) NULL,
    `order` int (11) DEFAULT 999,
    `createdDate` DateTime DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `IDX_CR_DF_CONN_RULE_ID`(`connectionRule_id`),
    CONSTRAINT `CR_DF_CR_IBFX` FOREIGN KEY (`connectionRule_id`) REFERENCES `ConnectionRule` (`id`)
    ) ENGINE=InnoDB;


