-- Network Provider Type

-- DROP ProviderType Constraint
SET @stmt_var=IF((SELECT 1 FROM Information_Schema.TABLE_CONSTRAINTS WHERE
					CONSTRAINT_SCHEMA = 'Network' AND
            		TABLE_NAME        = 'ProviderConfiguration' AND
		            CONSTRAINT_NAME   = 'Provider_Configuration_fk_providerType' AND
        		    CONSTRAINT_TYPE   = 'FOREIGN KEY') = 1,
        		   		'ALTER TABLE `Network`.`ProviderConfiguration` DROP FOREIGN KEY `Provider_Configuration_fk_providerType`',
        		   		'select 1');

PREPARE stmt from @stmt_var;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @stmt_var=IF((SELECT 1 FROM Information_Schema.TABLE_CONSTRAINTS WHERE
					CONSTRAINT_SCHEMA = 'Network' AND
            		TABLE_NAME        = 'ProviderInvocation' AND
		            CONSTRAINT_NAME   = 'ProviderInvocation_fk_providerType' AND
        		    CONSTRAINT_TYPE   = 'FOREIGN KEY') = 1,
        		   		'ALTER TABLE `Network`.`ProviderInvocation` DROP FOREIGN KEY `ProviderInvocation_fk_providerType`',
        		   		'select 1');

PREPARE stmt from @stmt_var;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;


-- Drop table table
DROP TABLE IF EXISTS Network.ProviderType;

-- Create Table
CREATE TABLE `Network`.`ProviderType` (
                                          `Id` int(11) NOT NULL AUTO_INCREMENT,
                                          `providerType` varchar(128) NOT NULL,
                                          `description` varchar(512) NOT NULL,
                                          `active` tinyint(1) DEFAULT 1,
                                          `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                          `createdBy` varchar(35) DEFAULT NULL,
                                          `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                          `lastModifiedBy` varchar(35) DEFAULT NULL,
                                          PRIMARY KEY (`Id`),
                                          CONSTRAINT ProviderType_UC_1 UNIQUE(`providerType`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


INSERT INTO Network.ProviderType (providerType, description, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('EBillOfLadingProvider', 'Provider for Ebill of Lading Documents', 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');
COMMIT;

-- ADD Constraint
ALTER TABLE `Network`.`ProviderConfiguration` ADD CONSTRAINT `Provider_Configuration_fk_providerType` FOREIGN KEY (`providerType`) REFERENCES `Network`.`ProviderType` (`providerType`);


-- Drop table table
DROP TABLE IF EXISTS Network.ProviderInvocation;

-- Create Table
CREATE TABLE `Network`.`ProviderInvocation` (
                                                `Id` int(11) NOT NULL AUTO_INCREMENT,
                                                `providerType` varchar(128) NOT NULL,
                                                `providerNetworkParticipantId` int(11) NOT NULL,
                                                `requestorNetworkParticipantId` int(11) NOT NULL,
                                                `requestType` varchar(128) NOT NULL,
                                                `requestId` varchar(128) NULL,
                                                `request` JSON NULL,
                                                `status` varchar(64) NOT NULL,
                                                `response` JSON NULL,
                                                `responseId` varchar(128) NULL,
                                                `active` tinyint(1) DEFAULT 1,
                                                `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                `createdBy` varchar(35) DEFAULT NULL,
                                                `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                `lastModifiedBy` varchar(35) DEFAULT NULL,
                                                PRIMARY KEY (`Id`),
                                                CONSTRAINT `ProviderInvocation_fk_providerType` FOREIGN KEY (`providerType`) REFERENCES `ProviderType` (`providerType`),
                                                CONSTRAINT `ProviderInvocation_fk_providerNp` FOREIGN KEY (`providerNetworkParticipantId`) REFERENCES `NetworkParticipant` (`Id`),
                                                CONSTRAINT `ProviderInvocation_fk_requestorNp` FOREIGN KEY (`requestorNetworkParticipantId`) REFERENCES `NetworkParticipant` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;