DROP TABLE IF EXISTS Network.EntityPartnerStagingDetails;
DROP TABLE IF EXISTS Network.EntityPartnerImportFile;

CREATE TABLE IF NOT EXISTS Network.EntityPartnerImportFile
(
    id              INT AUTO_INCREMENT PRIMARY KEY,
    entityType      VARCHAR(50)   NOT NULL,
    fileName        VARCHAR(512)  NOT NULL,
    fileDisplayName VARCHAR(512)  NULL,
    fileS3Path      VARCHAR(1024) NULL,
    importUser      VARCHAR(256)  NULL,
    importDate      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status          VARCHAR(50)   NOT NULL,
    INDEX idx_epif_entityType_importDate (entityType, importDate),
    INDEX idx_epif_status (status)
);


CREATE TABLE IF NOT EXISTS Network.EntityPartnerStagingDetails
(
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    fileId              INT           NOT NULL,
    entityType          VARCHAR(50)   NOT NULL,
    ceRowId             VARCHAR(20)   NULL,
    commercialEntityJson LONGTEXT     NULL,
    commercialEntityId  INT           NULL,
    importStatus        VARCHAR(50)   NULL,
    importStatusReason  TEXT          NULL,
    fileName            VARCHAR(512)  NULL,
    importFileLocation  VARCHAR(1024) NULL,
    createdBy           VARCHAR(256)  NULL,
    createdDate         DATETIME      NULL,
    lastModifiedBy      VARCHAR(256)  NULL,
    lastModifiedDate    DATETIME      NULL,
    CONSTRAINT FK_EntityPartnerStagingDetails_ImportFile
        FOREIGN KEY (fileId) REFERENCES Network.EntityPartnerImportFile(id),
    INDEX idx_epsd_file_entity (fileId, entityType),
    INDEX idx_epsd_file_entity_status (fileId, entityType, importStatus),
    INDEX idx_epsd_ceRowId (ceRowId)
);