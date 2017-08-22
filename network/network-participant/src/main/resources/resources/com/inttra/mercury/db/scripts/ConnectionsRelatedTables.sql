CREATE DATABASE IF NOT EXISTS Network;
USE Network;

DROP TABLE IF EXISTS Identifier;
DROP TABLE IF EXISTS NetworkParticipant;

CREATE TABLE NetworkParticipant (
  Id               INT NOT NULL AUTO_INCREMENT,
  globalId         VARCHAR(35) NULL DEFAULT NULL COMMENT 'Customer Service / Sales ID - may be from Salesforce\n',
  name             VARCHAR(80) NULL DEFAULT NULL COMMENT 'Default Name of Participant.' ,
  name1            VARCHAR(35) NULL DEFAULT NULL COMMENT 'Alt Name Segment used for EDI Purposes. ' ,
  name2            VARCHAR(35) NULL DEFAULT NULL COMMENT 'Alt Name Segment used for EDI Purposes.' ,
  registered       TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'Registered Parties have gone through a vetting process. Typically done during Company Registration. \n\n0. - Unregistered\n1 - Registered',
  globalParentId   INT(11) NULL DEFAULT NULL COMMENT 'NetworkParticipant ID of Corporate Head Company. It’s a logical grouping of all companies related. \n\n',
  status           VARCHAR(35),
  createdDate      DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy        VARCHAR(35),
  lastModifiedDate DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy   VARCHAR(35),
  PRIMARY KEY (Id)
);

CREATE TABLE Address (
  Id                   INT NOT NULL AUTO_INCREMENT,
  NetworkParticipantId INT,
  type                 VARCHAR(35),
  street1              VARCHAR(35),
  street2              VARCHAR(35),
  street3              VARCHAR(35),
  street4              VARCHAR(35),
  city                 VARCHAR(35),
  subdivision          VARCHAR(35),
  country              VARCHAR(35),
  latitude             VARCHAR(35),
  longitude            VARCHAR(35),
  geoLocationId        VARCHAR(35),
  url                  VARCHAR(256),
  createdDate          DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy            VARCHAR(35),
  lastModifiedDate     DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy       VARCHAR(35),
  PRIMARY KEY (Id),
  FOREIGN KEY (NetworkParticipantId)
  REFERENCES NetworkParticipant (Id)
);

CREATE TABLE Identifier (
  NetworkParticipantId INT,
  type                 VARCHAR(35) NOT NULL,
  effectiveFrom        DATETIME NOT NULL,
  effectiveUntil       DATETIME,
  value                VARCHAR(35),
  lastModifiedDate     DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy       VARCHAR(35),
  FOREIGN KEY (NetworkParticipantId)
  REFERENCES NetworkParticipant (Id)
);

CREATE TABLE NetworkFunction (-- Location Function
  networkParticipantId INT,
  functionCode        VARCHAR(35) NOT NULL CHECK (functionCode IN (
    'Carrier_VO',
    'Shipper',
    'Forwarder',
    'Carrier_NVO',
    'NotifyParty',
    'Consignee',
    'Requestor',
    'Agent',
    'UltimateConsignee',
    'OriginalShipper',
    'Supplier',
    'Manufacturer',
    'CustomsBroker')),
  active              TINYINT(1) NULL DEFAULT NULL,
  lastModifiedDate    DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy      VARCHAR(35), -- FK to User
  PRIMARY KEY(NetworkParticipantId, functionCode),
  FOREIGN KEY (networkParticipantId)
  REFERENCES NetworkParticipant (Id)
);

CREATE TABLE `Alias` (
	`id` INT(11) UNSIGNED NOT NULL AUTO_INCREMENT,
	`ownerType` VARCHAR(35) NOT NULL,
	`ownerId` INT(11) UNSIGNED NOT NULL,
	`alias` VARCHAR(35) NOT NULL,
	`refType` VARCHAR(35) NOT NULL,
	`refId` INT(11) UNSIGNED NOT NULL,
	`prime` TINYINT(1) UNSIGNED NOT NULL DEFAULT '0',
	`active` TINYINT(1) UNSIGNED NOT NULL DEFAULT '1',
	`lastModifiedDate` DATETIME NULL DEFAULT NULL,
	`lastModifiedBy` VARCHAR(35) NULL DEFAULT NULL,
	PRIMARY KEY (`id`),
	INDEX `ownerId` (`ownerId`)
);
