CREATE DATABASE IF NOT EXISTS Network;
USE Network;

DROP TABLE IF EXISTS Identifier;
DROP TABLE IF EXISTS Address;
DROP TABLE IF EXISTS NetworkParticipant;

CREATE TABLE NetworkParticipant (
  Id               INT NOT NULL AUTO_INCREMENT,
  type             VARCHAR(35),
  globalId         VARCHAR(35),
  name             VARCHAR(70),
  name1            VARCHAR(35),
  name2            VARCHAR(35),
  status           VARCHAR(35),
  statusDate       DATETIME,
  statusBy         VARCHAR(35),
  createdDate      DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy        VARCHAR(35),
  lastModifiedDate DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy   VARCHAR(35),
  PRIMARY KEY (Id)
);


ALTER TABLE NetworkParticipant
DROP COLUMN statusBy,
DROP COLUMN statusDate,
DROP COLUMN type,
CHANGE COLUMN globalId globalId VARCHAR(35) NULL DEFAULT NULL COMMENT 'Customer Service / Sales ID - may be from Salesforce\n' ,
CHANGE COLUMN name name VARCHAR(80) NULL DEFAULT NULL COMMENT 'Default Name of Participant.' ,
CHANGE COLUMN name1 name1 VARCHAR(35) NULL DEFAULT NULL COMMENT 'Alt Name Segment used for EDI Purposes. ' ,
CHANGE COLUMN name2 name2 VARCHAR(35) NULL DEFAULT NULL COMMENT 'Alt Name Segment used for EDI Purposes.' ,
ADD COLUMN registered TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'Registered Parties have gone through a vetting process. Typically done during Company Registration. \n\n0. - Unregistered\n1 - Registered' AFTER name2,
ADD COLUMN globalParentId INT(11) NULL DEFAULT NULL COMMENT 'NetworkParticipant ID of Corporate Head Company. It’s a logical grouping of all companies related. \n\n' AFTER registered,
ADD INDEX id_idx (globalParentId ASC);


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
  Id                   INT NOT NULL AUTO_INCREMENT,
  NetworkParticipantId INT,
  type                 VARCHAR(35),
  effectiveFrom        DATETIME,
  effectiveUntil       DATETIME,
  value                VARCHAR(35),
  createdDate          DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy            VARCHAR(35),
  lastModifiedDate     DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy       VARCHAR(35),
  PRIMARY KEY (Id),
  FOREIGN KEY (NetworkParticipantId)
  REFERENCES NetworkParticipant (Id)
);

ALTER TABLE Identifier
DROP COLUMN createdBy,
DROP COLUMN createdDate,
DROP COLUMN Id,
CHANGE COLUMN type type VARCHAR(35) NOT NULL ,
CHANGE COLUMN effectiveFrom effectiveFrom DATETIME NOT NULL,
DROP PRIMARY KEY;

CREATE TABLE NetworkFunction (-- Location Function
  networkParticipantId INT,
  Id                  INT NOT NULL AUTO_INCREMENT,
  functionCode        VARCHAR(35) CHECK (functionCode IN (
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
  createdDate         DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy           VARCHAR(35), -- FK to User
  lastModifiedDate    DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy      VARCHAR(35), -- FK to User
  PRIMARY KEY (Id),
  FOREIGN KEY (networkParticipantId)
  REFERENCES NetworkParticipant (Id)
);

ALTER TABLE NetworkFunction
DROP COLUMN createdBy,
DROP COLUMN createdDate,
DROP COLUMN Id,
CHANGE COLUMN functionCode functionCode VARCHAR(35) NOT NULL ,
ADD COLUMN active TINYINT(1) NULL DEFAULT NULL AFTER functionCode,
DROP PRIMARY KEY;

ALTER TABLE NetworkFunction
ADD PRIMARY KEY(NetworkParticipantId, functionCode);



