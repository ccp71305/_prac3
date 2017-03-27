USE Network;

DROP TABLE IF EXISTS IntegrationProfileFormatAttribute;
DROP TABLE IF EXISTS IntegrationProfileFormat;
DROP TABLE IF EXISTS IntegrationProfileFormatAttrType;
DROP TABLE IF EXISTS IntegrationProfileAttribute;
DROP TABLE IF EXISTS IntegrationProfile;
DROP TABLE IF EXISTS IntegrationProfileAttributeType;
DROP TABLE IF EXISTS IntegrationProtocol;
DROP TABLE IF EXISTS Format;
DROP TABLE IF EXISTS Context;
DROP TABLE IF EXISTS Module;


CREATE TABLE Module (
  code             VARCHAR(70),
  description      VARCHAR(256),
  createdDate      DATETIME,
  createdBy        INT,
  lastModifiedDate DATETIME,
  lastModifiedBy   INT,
  PRIMARY KEY (code)
);

CREATE TABLE Context (
  code             VARCHAR(70),
  moduleCode       VARCHAR(70), -- is code and moduleCode 1:1??? as we are making code PK
  description      VARCHAR(256),
  createdDate      DATETIME,
  createdBy        INT,
  lastModifiedDate DATETIME,
  lastModifiedBy   INT,
  PRIMARY KEY (code),
  FOREIGN KEY (moduleCode)
  REFERENCES Module (code)
);

CREATE TABLE Format (
  Id               INT NOT NULL AUTO_INCREMENT,
  code             VARCHAR(70),
  format           VARCHAR(70),
  directionCode    VARCHAR(70) CHECK (directionCode IN (
    'Inbound',
    'Outbound',
    'Synchronous')),
  envelopeCode     VARCHAR(70) CHECK (envelopeCode IN (
    'XML',
    'EDIFACT',
    'X.12',
    'CSV',
    'JSON')),
  contextCode      VARCHAR(70),
  description      VARCHAR(256),
  inttraVersion    VARCHAR(35),
  envelopeVersion  VARCHAR(35),
  grouped          BOOLEAN,
  active           BOOLEAN,
  createdDate      DATETIME,
  createdBy        INT,
  lastModifiedDate DATETIME,
  lastModifiedBy   INT,
  PRIMARY KEY (Id),
  FOREIGN KEY (contextCode)
  REFERENCES Context (code)
);

CREATE TABLE IntegrationProtocol (
  code             VARCHAR(70), -- is code and transportCode 1:1??? as we are making code PK
  transportCode    VARCHAR(70) CHECK (transportCode IN (
    'HTTP',
    'Email',
    'SMS')),
  description      VARCHAR(256),
  createdDate      DATETIME,
  createdBy        INT,
  lastModifiedDate DATETIME,
  lastModifiedBy   INT,
  PRIMARY KEY (code)
);

CREATE TABLE IntegrationProfileAttributeType (
  code                    VARCHAR(70), -- is code and integrationProtocolCode 1:1??? as we are making code PK
  integrationProtocolCode VARCHAR(70),
  description             VARCHAR(256),
  createdDate             DATETIME,
  createdBy               INT,
  lastModifiedDate        DATETIME,
  lastModifiedBy          INT,
  PRIMARY KEY (code),
  FOREIGN KEY (integrationProtocolCode)
  REFERENCES IntegrationProtocol (code)
);

CREATE TABLE IntegrationProfile (
  Id                      INT NOT NULL AUTO_INCREMENT,
  networkParticipantId    VARCHAR(36), -- noted that this will change to an int in a subsequent pass
  name                    VARCHAR(256),
  integrationProtocolCode VARCHAR(70),
  status                  VARCHAR(35) CHECK (status IN ('Pending', 'Inactive', 'Suspended', 'Active')),
  createdDate             DATETIME,
  createdBy               INT,
  lastModifiedDate        DATETIME,
  lastModifiedBy          INT,
  PRIMARY KEY (Id),
  FOREIGN KEY (NetworkParticipantId)
  REFERENCES NetworkParticipant (Id),
  FOREIGN KEY (integrationProtocolCode)
  REFERENCES IntegrationProtocol (code)
);

CREATE TABLE IntegrationProfileAttribute (
  Id                             INT NOT NULL AUTO_INCREMENT,
  integrationProfileId           INT,
  integrationProfileAttrTypeCode VARCHAR(70),
  value                          VARCHAR(256),
  createdDate                    DATETIME,
  createdBy                      INT,
  lastModifiedDate               DATETIME,
  lastModifiedBy                 INT,
  PRIMARY KEY (Id),
  FOREIGN KEY (integrationProfileId)
  REFERENCES IntegrationProfile (Id),
  FOREIGN KEY (integrationProfileAttrTypeCode)
  REFERENCES IntegrationProfileAttributeType (code)
);

CREATE TABLE IntegrationProfileFormatAttrType (
  code             VARCHAR(70), -- is code and envelopeCode 1:1??? as we are making code PK
  envelopeCode     VARCHAR(70) CHECK (envelopeCode IN (
    'XML',
    'EDIFACT',
    'X.12',
    'CSV',
    'JSON')),
  description      VARCHAR(256),
  createdDate      DATETIME,
  createdBy        INT,
  lastModifiedDate DATETIME,
  lastModifiedBy   INT,
  PRIMARY KEY (code)
);

CREATE TABLE IntegrationProfileFormat (
  Id                   INT NOT NULL AUTO_INCREMENT,
  integrationProfileId INT,
  formatId             INT,
  transformerName      VARCHAR(512),
  active               BOOLEAN,
  createdDate          DATETIME,
  createdBy            INT,
  lastModifiedDate     DATETIME,
  lastModifiedBy       INT,
  PRIMARY KEY (Id),
  FOREIGN KEY (integrationProfileId)
  REFERENCES IntegrationProfile (Id),
  FOREIGN KEY (formatId)
  REFERENCES Format (Id)
);

CREATE TABLE IntegrationProfileFormatAttribute (
  Id                                   INT NOT NULL AUTO_INCREMENT,
  integrationProfileFormatId           INT,
  integrationProfileFormatAttrTypeCode VARCHAR(70),
  value                                VARCHAR(256),
  createdDate                          DATETIME,
  createdBy                            INT,
  lastModifiedDate                     DATETIME,
  lastModifiedBy                       INT,
  PRIMARY KEY (Id),
  FOREIGN KEY (integrationProfileFormatId)
  REFERENCES IntegrationProfileFormat (Id),
  FOREIGN KEY (integrationProfileFormatAttrTypeCode)
  REFERENCES IntegrationProfileFormatAttrType (Code)
);
