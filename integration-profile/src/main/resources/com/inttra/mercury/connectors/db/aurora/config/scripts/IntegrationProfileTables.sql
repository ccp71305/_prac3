USE Network;

CREATE TABLE Transport (
    Id VARCHAR(36),
    code VARCHAR(70),
    description VARCHAR(256),
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id)
);

CREATE TABLE Envelope (
    Id VARCHAR(36),
    code VARCHAR(70),
    description VARCHAR(256),
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id)
);

CREATE TABLE Direction (
    Id VARCHAR(36),
    code VARCHAR(70),
    description VARCHAR(256),
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id)
);

CREATE TABLE Module (
    Id VARCHAR(36),
    code VARCHAR(70),
    description VARCHAR(256),
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id)
);

CREATE TABLE Context (
    Id VARCHAR(36),
    moduleId VARCHAR(36),
    code VARCHAR(70),
    description VARCHAR(256),
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (moduleId)
		REFERENCES Module (Id)
);

CREATE TABLE Format (
    Id VARCHAR(36),
    code VARCHAR(70),
    format VARCHAR(256),
    directionId VARCHAR(36),
    envelopeId VARCHAR(36),
    contextId VARCHAR(36),
    description VARCHAR(256),
    inttraVersion VARCHAR(36),
    envelopeVersion VARCHAR(36),
    grouped BOOLEAN,
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (directionId)
        REFERENCES Direction (Id),
    FOREIGN KEY (envelopeId)
        REFERENCES Envelope (Id),
    FOREIGN KEY (envelopeId)
        REFERENCES Envelope (Id),
    FOREIGN KEY (contextId)
        REFERENCES Context (Id)
);

CREATE TABLE IntegrationProtocol (
    Id VARCHAR(36),
    transportId VARCHAR(36),
    code VARCHAR(70),
    description VARCHAR(256),
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (transportId)
		REFERENCES Transport (Id)
);

CREATE TABLE IntegrationProfileAttributeType (
    Id VARCHAR(36),
    integrationProtocolId VARCHAR(36),
    code VARCHAR(70),
    description VARCHAR(256),
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (integrationProtocolId)
		REFERENCES IntegrationProtocol (Id)
);

CREATE TABLE IntegrationProfile (
    Id VARCHAR(36),
    networkParticipantId VARCHAR(36),
    name VARCHAR(256),
    integrationProtocolId VARCHAR(35),
    status VARCHAR(35),
    statusDate DATETIME,
    statusBy VARCHAR(35),
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
	FOREIGN KEY (NetworkParticipantId)
		REFERENCES NetworkParticipant (Id)
);

CREATE TABLE IntegrationProfileAttribute (
    Id VARCHAR(36),
    integrationProfileId VARCHAR(36),
    integrationProfileAttrTypId VARCHAR(36),
    value VARCHAR(256),
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (integrationProfileId)
		REFERENCES IntegrationProfile (Id),
	FOREIGN KEY (integrationProfileAttrTypId)
		REFERENCES IntegrationProfileAttributeType (Id)
);

CREATE TABLE IntegrationProfileFormat (
    Id VARCHAR(36),
    integrationProfileId VARCHAR(36),
    formatId VARCHAR(36),
    transformerName VARCHAR(512),
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (integrationProfileId)
        REFERENCES IntegrationProfile (Id),
    FOREIGN KEY (formatId)
        REFERENCES Format (Id)
);

CREATE TABLE IntegrationProfileFormatAttrTyp (
    Id VARCHAR(36),
    envelopeId VARCHAR(36),
    code VARCHAR(70),
    description VARCHAR(256),
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (envelopeId)
		REFERENCES Envelope (Id)
);

CREATE TABLE IntegrationProfileFormatAttribute (
    Id VARCHAR(36),
    integrationProfileFormatId VARCHAR(36),
    integrationProfileFormatAttrTypId VARCHAR(36),
    value VARCHAR(256),
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (integrationProfileFormatId)
		REFERENCES IntegrationProfileFormat (Id),
        FOREIGN KEY (integrationProfileFormatAttrTypId)
		REFERENCES IntegrationProfileFormatAttrTyp (Id)
);


