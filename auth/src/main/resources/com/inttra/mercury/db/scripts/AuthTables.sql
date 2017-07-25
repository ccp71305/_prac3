USE Network;

CREATE TABLE Client (
  clientId 				  VARCHAR(256),
  clientSecret			VARCHAR(256),
  clientName 			  VARCHAR(256),
  clientType    		VARCHAR(35)  CHECK (clientType IN ('Application', 'Webservice')),
  tokenExpiryType		VARCHAR(35)  CHECK (tokenExpiryType IN ('InactivityTimeout', 'FixedTimeout')),
  tokenTTL				  INT,
  status            VARCHAR(35) CHECK (status IN ('Pending', 'Inactive', 'Suspended', 'Active')),
  createdDate       DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy         VARCHAR(35), -- FK to User
  lastModifiedDate  DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy    VARCHAR(35), -- FK to User
  PRIMARY KEY (clientId)
);

CREATE TABLE Token (
  accessToken			    VARCHAR(256),
  clientId 				    VARCHAR(256),
  userId				      INT,
  grantType				    VARCHAR(35)  CHECK (grantType IN ('client_credentials', 'authorization_code', 'password')),
  tokenExpiryType		  VARCHAR(35)  CHECK (tokenExpiryType IN ('InactivityTimeout', 'FixedTimeout')),
  tokenTTL				    INT,
  tokenGeneratedUtc		DATETIME,
  tokenLastAccessUtc	DATETIME,
  PRIMARY KEY (accessToken)
);

ALTER TABLE Token ADD COLUMN userDetails VARCHAR(2000) AFTER tokenLastAccessUtc;
ALTER TABLE Token ADD CHECK (grantType IN ('client_credentials', 'authorization_code', 'password', 'session_key'));

