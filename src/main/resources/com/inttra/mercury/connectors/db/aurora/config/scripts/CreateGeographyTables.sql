USE Network;

drop table if exists Location;
drop table if exists Subdivision;
drop table if exists Country;

CREATE TABLE Country (
    Id VARCHAR(36),
    standardName VARCHAR(35),
    latitude VARCHAR(35),
    longitude VARCHAR(35),
    status VARCHAR(35),
    statusDate DATETIME,
    statusBy VARCHAR(35),
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id)
);

CREATE TABLE CountryIdentifier (
    countryReferenceId VARCHAR(36),
    Id VARCHAR(36),
    type VARCHAR(35),
    value VARCHAR(35),
    effectiveFrom DATETIME,
    effectiveUntil DATETIME,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (countryReferenceId)
        REFERENCES Country (Id)
);

CREATE TABLE CountryAKA (
    countryReferenceId VARCHAR(36),
    Id VARCHAR(36),
    alternativeName VARCHAR(35),
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (countryReferenceId)
        REFERENCES Country (Id)
);


CREATE TABLE Subdivision (
    Id VARCHAR(36),
    countryReferenceId VARCHAR(36),
    standardName VARCHAR(35),
    latitude VARCHAR(35),
    longitude VARCHAR(35),
    status VARCHAR(35),
    statusDate DATETIME,
    statusBy VARCHAR(35),
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (countryReferenceId)
        REFERENCES Country (Id)
);

CREATE TABLE SubdivisionIdentifier (
    subdivisionReferenceId VARCHAR(36),
    Id VARCHAR(36),
    type VARCHAR(35),
    value VARCHAR(35),
    effectiveFrom DATETIME,
    effectiveUntil DATETIME,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (subdivisionReferenceId)
        REFERENCES Subdivision (Id)
);

CREATE TABLE SubdivisionAKA (
    subdivisionReferenceId VARCHAR(36),
    Id VARCHAR(36),
    alternativeName VARCHAR(35),
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (subdivisionReferenceId)
        REFERENCES Subdivision (Id)
);

CREATE TABLE Location (
    Id VARCHAR(36),
    countryReferenceId VARCHAR(36),
    subdivisionReferenceId VARCHAR(36),
    standardName VARCHAR(35),
    latitude VARCHAR(35),
    longitude VARCHAR(35),
    status VARCHAR(35),
    statusDate DATETIME,
    statusBy VARCHAR(35),
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (countryReferenceId)
        REFERENCES Country (Id),
    FOREIGN KEY (subdivisionReferenceId)
        REFERENCES Subdivision (Id)
);

CREATE TABLE LocationIdentifier (
    locationReferenceId VARCHAR(36),
    Id VARCHAR(36),
    type VARCHAR(35),
    value VARCHAR(35),
    effectiveFrom DATETIME,
    effectiveUntil DATETIME,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (locationReferenceId)
        REFERENCES Location (Id)
);

CREATE TABLE LocationAKA (
    locationReferenceId VARCHAR(36),
    Id VARCHAR(36),
    alternativeName VARCHAR(35),
    active BOOLEAN,
    createdDate DATETIME,
    createdBy VARCHAR(35),
    lastModifiedDate DATETIME,
    lastModifiedBy VARCHAR(35),
    PRIMARY KEY (Id),
    FOREIGN KEY (locationReferenceId)
        REFERENCES Location (Id)
);