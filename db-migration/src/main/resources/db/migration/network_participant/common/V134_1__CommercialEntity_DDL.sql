DROP TABLE IF EXISTS CommercialEntityContactMap;
DROP TABLE IF EXISTS CommercialEntityAddressMap;
DROP TABLE IF EXISTS CommercialEntityNetworkParticipantMap;
DROP TABLE IF EXISTS CommercialEntityContractMap;

DROP TABLE IF EXISTS CommercialEntity;
DROP TABLE IF EXISTS CommercialEntityContact;
DROP TABLE IF EXISTS CommercialEntityAddress;
DROP TABLE IF EXISTS CommercialEntityContract;

CREATE TABLE CommercialEntity (
    id INT AUTO_INCREMENT PRIMARY KEY,
    companyLegalName VARCHAR(128) NOT NULL,
    enterpriseId VARCHAR(256),
    taxId VARCHAR(512),
    status VARCHAR(256) NOT NULL,
    additionalInfo TEXT,
    createdBy VARCHAR(255) NOT NULL,
    createdOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updatedBy VARCHAR(255) NOT NULL,
    updatedOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_enterpriseId (enterpriseId),
    INDEX idx_companyLegalName (companyLegalName)
);
 
CREATE TABLE CommercialEntityContact (
    id INT AUTO_INCREMENT PRIMARY KEY,
    contactName VARCHAR(256) NOT NULL,
    contactEmail VARCHAR(256) NOT NULL,
    contactType VARCHAR(256)  NOT NULL,
    isPrimary BOOLEAN DEFAULT FALSE NOT NULL,
    createdBy VARCHAR(255) NOT NULL,
    createdOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updatedBy VARCHAR(255) NOT NULL,
    updatedOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_contactEmail (contactEmail)
);
 
CREATE TABLE CommercialEntityContactMap (
    id INT AUTO_INCREMENT PRIMARY KEY,
    commercialEntityId INT NOT NULL,
    contactId INT NOT NULL,
    createdBy VARCHAR(255) NOT NULL,
    createdOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    FOREIGN KEY (commercialEntityId) REFERENCES CommercialEntity(id),
    FOREIGN KEY (contactId) REFERENCES CommercialEntityContact(id),
    UNIQUE KEY uk_commercialEntity_contact (commercialEntityId, contactId),
    INDEX idx_commercialEntityId (commercialEntityId),
    INDEX idx_contactId (contactId)
);
 
CREATE TABLE CommercialEntityAddress (
    id INT AUTO_INCREMENT PRIMARY KEY,
    street VARCHAR(256) NOT NULL,
    city VARCHAR(256) NOT NULL,
    stateProvinceSubdivision VARCHAR(256),
    postalCode VARCHAR(256) NOT NULL,
    country VARCHAR(256) NOT NULL,
    addressType VARCHAR(256)  NOT NULL,
    isPrimary BOOLEAN DEFAULT FALSE NOT NULL,
    createdBy VARCHAR(255) NOT NULL,
    createdOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updatedBy VARCHAR(255) NOT NULL,
    updatedOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_city (city),
    INDEX idx_country (country),
    INDEX idx_postalCode (postalCode)
);
 
CREATE TABLE CommercialEntityAddressMap (
    id INT AUTO_INCREMENT PRIMARY KEY,
    commercialEntityId INT NOT NULL,
    addressId INT NOT NULL,
    createdBy VARCHAR(255) NOT NULL,
    createdOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    FOREIGN KEY (commercialEntityId) REFERENCES CommercialEntity(id),
    FOREIGN KEY (addressId) REFERENCES CommercialEntityAddress(id),
    UNIQUE KEY uk_commercialEntity_address (commercialEntityId, addressId),
    INDEX idx_commercialEntityId (commercialEntityId),
    INDEX idx_addressId (addressId)
);
 
CREATE TABLE CommercialEntityNetworkParticipantMap (
    id INT AUTO_INCREMENT PRIMARY KEY,
    commercialEntityId INT NOT NULL,
    networkParticipantId INT NOT NULL,
    createdBy VARCHAR(255) NOT NULL,
    createdOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    FOREIGN KEY (commercialEntityId) REFERENCES CommercialEntity(id),
    FOREIGN KEY (networkParticipantId) REFERENCES NetworkParticipant(id),
    UNIQUE KEY uk_commercialEntity_networkParticipant (commercialEntityId, networkParticipantId),
    UNIQUE KEY uk_networkParticipant_single_mapping (networkParticipantId),
    INDEX idx_commercialEntityId (commercialEntityId),
    INDEX idx_networkParticipantId (networkParticipantId)
);
 
CREATE TABLE CommercialEntityContract (
    id INT AUTO_INCREMENT PRIMARY KEY,
    contractNumber VARCHAR(256) NOT NULL,
    contractName VARCHAR(1024),
    startDate DATE NOT NULL,
    endDate DATE,
    contractStatus VARCHAR(256) NOT NULL,
    createdBy VARCHAR(255) NOT NULL,
    createdOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updatedBy VARCHAR(255) NOT NULL,
    updatedOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_contractNumber (contractNumber),
    INDEX idx_contractStatus (contractStatus)
);
 
CREATE TABLE CommercialEntityContractMap (
    id INT AUTO_INCREMENT PRIMARY KEY,
    commercialEntityId INT NOT NULL,
    contractId INT NOT NULL,
    createdBy VARCHAR(255) NOT NULL,
    createdOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    FOREIGN KEY (commercialEntityId) REFERENCES CommercialEntity(id),
    FOREIGN KEY (contractId) REFERENCES CommercialEntityContract(id),
    UNIQUE KEY uk_commercialEntity_contract (commercialEntityId, contractId),
    INDEX idx_commercialEntityId (commercialEntityId),
    INDEX idx_contractId (contractId)
);
