USE Network;

DROP TABLE IF EXISTS LocationIdentifier;
DROP TABLE IF EXISTS LocationFunction;
DROP TABLE IF EXISTS LocationAKA;
DROP TABLE IF EXISTS Location;
DROP TABLE IF EXISTS LocationIdentifierType;
DROP TABLE IF EXISTS Function;

DROP TABLE IF EXISTS SubdivisionIdentifier;
DROP TABLE IF EXISTS SubdivisionAKA;
DROP TABLE IF EXISTS Subdivision;
DROP TABLE IF EXISTS SubdivisionIdentifierType;

DROP TABLE IF EXISTS CountryIdentifier;
DROP TABLE IF EXISTS CountryAKA;
DROP TABLE IF EXISTS Country;
DROP TABLE IF EXISTS CountryIdentifierType;


DROP TABLE IF EXISTS GeographyStatusCode;

CREATE TABLE GeographyStatusCode (
  statusCode       VARCHAR(35),
  statusCodeDef    VARCHAR(256),
  createdDate      DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy        VARCHAR(35), -- FK to User
  lastModifiedDate DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy   VARCHAR(35), -- FK to User
  PRIMARY KEY (statusCode)
);

CREATE TABLE CountryIdentifierType (
  countryIdentifierType    VARCHAR(35),
  countryIdentifierTypeDef VARCHAR(256),
  active                   BOOLEAN,
  createdDate              DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy                VARCHAR(35), -- FK to User
  lastModifiedDate         DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy           VARCHAR(35), -- FK to User
  PRIMARY KEY (countryIdentifierType)
);

CREATE TABLE Country (
  Id               INT NOT NULL AUTO_INCREMENT,
  standardName     VARCHAR(70),
  latitude         VARCHAR(35),
  longitude        VARCHAR(35),
  statusCode       VARCHAR(35), -- FK to Status Code table? Would be ID, integer?
  statusDate       DATETIME DEFAULT CURRENT_TIMESTAMP,
  statusBy         VARCHAR(35), -- FK to User, Integer?
  createdDate      DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy        VARCHAR(35), -- FK to User, Integer?
  lastModifiedDate DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy   VARCHAR(35), -- FK to User, Integer?
  PRIMARY KEY (Id),
  FOREIGN KEY (statusCode)
  REFERENCES GeographyStatusCode (statusCode) -- User?
);

CREATE TABLE CountryIdentifier (
  countryReferenceId INT,
  Id                 INT NOT NULL AUTO_INCREMENT,
  type               VARCHAR(35), -- fk, integer?
  value              VARCHAR(35),
  effectiveFrom      DATETIME,
  effectiveUntil     DATETIME,
  createdDate        DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy          VARCHAR(35), -- FK to User
  lastModifiedDate   DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy     VARCHAR(35), -- FK to User
  PRIMARY KEY (Id),
  FOREIGN KEY (countryReferenceId)
  REFERENCES Country (Id),
  FOREIGN KEY (type)
  REFERENCES CountryIdentifierType (countryIdentifierType) -- User?
);

CREATE TABLE CountryAKA (-- see PK, FK questions above
  countryReferenceId INT,
  Id                 INT NOT NULL AUTO_INCREMENT,
  alternativeName    VARCHAR(70),
  active             BOOLEAN,
  createdDate        DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy          VARCHAR(35), -- FK to User
  lastModifiedDate   DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy     VARCHAR(35), -- FK to User
  PRIMARY KEY (Id),
  FOREIGN KEY (countryReferenceId) -- User
  REFERENCES Country (Id)
);

CREATE TABLE SubdivisionIdentifierType (-- see PK, FK questions above
  subdivisionIdentifierType    VARCHAR(35),
  subdivisionIdentifierTypeDef VARCHAR(256),
  active                       BOOLEAN,
  createdDate                  DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy                    VARCHAR(35), -- FK to User
  lastModifiedDate             DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy               VARCHAR(35), -- FK to User
  PRIMARY KEY (subdivisionIdentifierType)
);

CREATE TABLE Subdivision (-- see PK, FK questions above
  Id                 INT NOT NULL AUTO_INCREMENT,
  countryReferenceId INT,
  standardName       VARCHAR(70),
  latitude           VARCHAR(35),
  longitude          VARCHAR(35),
  statusCode         VARCHAR(35),
  statusDate         DATETIME DEFAULT CURRENT_TIMESTAMP,
  statusBy           VARCHAR(35), -- FK to User
  createdDate        DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy          VARCHAR(35), -- FK to User
  lastModifiedDate   DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy     VARCHAR(35), -- FK to User
  PRIMARY KEY (Id),
  FOREIGN KEY (statusCode)
  REFERENCES GeographyStatusCode (statusCode),
  FOREIGN KEY (countryReferenceId)
  REFERENCES Country (Id) -- User?
);

CREATE TABLE SubdivisionIdentifier (-- see PK, FK questions above
  subdivisionReferenceId INT,
  Id                     INT NOT NULL AUTO_INCREMENT,
  type                   VARCHAR(35),
  value                  VARCHAR(35),
  effectiveFrom          DATETIME,
  effectiveUntil         DATETIME,
  createdDate            DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy              VARCHAR(35), -- FK to User
  lastModifiedDate       DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy         VARCHAR(35), -- FK to User
  PRIMARY KEY (Id),
  FOREIGN KEY (subdivisionReferenceId)
  REFERENCES Subdivision (Id),
  FOREIGN KEY (type)
  REFERENCES SubdivisionIdentifierType (subdivisionIdentifierType) -- User?
);

CREATE TABLE SubdivisionAKA (-- see PK, FK questions above
  subdivisionReferenceId INT,
  Id                     INT NOT NULL AUTO_INCREMENT,
  alternativeName        VARCHAR(70),
  active                 BOOLEAN,
  createdDate            DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy              VARCHAR(35), -- FK to User
  lastModifiedDate       DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy         VARCHAR(35), -- FK to User
  PRIMARY KEY (Id),
  FOREIGN KEY (subdivisionReferenceId)
  REFERENCES Subdivision (Id) -- User
);

CREATE TABLE LocationIdentifierType (
  locationIdentifierType    VARCHAR(35),
  locationIdentifierTypeDef VARCHAR(256),
  active                    BOOLEAN ,
  createdDate               DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy                 VARCHAR(35), -- FK to User
  lastModifiedDate          DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy            VARCHAR(35), -- FK to User
  PRIMARY KEY (locationIdentifierType)
);

CREATE TABLE Function (
  functionCode     VARCHAR(35),
  functionDef      VARCHAR(256),
  active           BOOLEAN,
  createdDate      DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy        VARCHAR(35), -- FK to User
  lastModifiedDate DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy   VARCHAR(35), -- FK to User
  PRIMARY KEY (functionCode)
);

CREATE TABLE Location (-- see PK, FK questions above
  Id                     INT NOT NULL AUTO_INCREMENT,
  countryReferenceId     INT,
  subdivisionReferenceId INT,
  standardName           VARCHAR(256),
  latitude               VARCHAR(35),
  longitude              VARCHAR(35),
  statusCode             VARCHAR(35),
  statusDate             DATETIME,
  statusBy               VARCHAR(35), -- FK to User
  createdDate            DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy              VARCHAR(35), -- FK to User
  lastModifiedDate       DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy         VARCHAR(35), -- FK to User
  PRIMARY KEY (Id),
  FOREIGN KEY (statusCode) -- User?
  REFERENCES GeographyStatusCode (statusCode),
  FOREIGN KEY (countryReferenceId)
  REFERENCES Country (Id),
  FOREIGN KEY (subdivisionReferenceId)
  REFERENCES Subdivision (Id)
);

CREATE TABLE LocationIdentifier (-- see PK, FK questions above
  locationReferenceId INT,
  Id                  INT NOT NULL AUTO_INCREMENT,
  type                VARCHAR(35),
  value               VARCHAR(35),
  effectiveFrom       DATETIME,
  effectiveUntil      DATETIME,
  createdDate         DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy           VARCHAR(35), -- FK to User
  lastModifiedDate    DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy      VARCHAR(35), -- FK to User
  PRIMARY KEY (Id),
  FOREIGN KEY (locationReferenceId) -- User?
  REFERENCES Location (Id),
  FOREIGN KEY (type) -- User?
  REFERENCES LocationIdentifierType (locationIdentifierType)
);

CREATE TABLE LocationFunction (-- Location Function
  locationReferenceId INT,
  Id                  INT NOT NULL AUTO_INCREMENT,
  functionCode        VARCHAR(35), -- Just a single column, Function ID, FK to Location Function Reference table
  active              BOOLEAN,
  createdDate         DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy           VARCHAR(35), -- FK to User
  lastModifiedDate    DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy      VARCHAR(35), -- FK to User
  PRIMARY KEY (Id),
  FOREIGN KEY (locationReferenceId)
  REFERENCES Location (Id),
  FOREIGN KEY (functionCode)
  REFERENCES Function (functionCode) -- User?
);

CREATE TABLE LocationAKA (
  locationReferenceId INT,
  Id                  INT NOT NULL AUTO_INCREMENT,
  alternativeName     VARCHAR(256),
  active              BOOLEAN,
  createdDate         DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy           VARCHAR(35), -- FK to User
  lastModifiedDate    DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy      VARCHAR(35), -- FK to User
  PRIMARY KEY (Id),
  FOREIGN KEY (locationReferenceId)
  REFERENCES Location (Id) -- User
);