DELETE
FROM Network.IntegrationProfileFormatAttribute
WHERE integrationProfileFormatId IN (SELECT Id
                                     FROM Network.IntegrationProfileFormat ipf
                                     WHERE ipf.formatId IN (SELECT id FROM Network.Format WHERE format = 'WEBBL'));

DELETE
FROM Network.IntegrationProfileFormat
WHERE formatId IN (SELECT id FROM Network.Format WHERE format = 'WEBBL');

DELETE
FROM Network.Format
where format = 'WEBBL';

DELETE
FROM Network.Context
where moduleCode = 'WebBL';

INSERT INTO Network.Context (code, moduleCode, description, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES ('submitWebBL', 'WebBL', 'Submit Web BL to INTTRA', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.Context (code, moduleCode, description, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES ('publishWebBL', 'WebBL', 'Publish Web BL', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.Format (code, format, directionCode, envelopeCode, contextCode, description, inttraVersion,
                            envelopeVersion, grouped, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy,
                            archiveFormatType)
VALUES ('WEBBL_PDF', 'WEBBL', 'inbound', 'PDF', 'submitWebBL', 'WEBBL_PDF', '1', NULL, 0, 1, CURRENT_TIMESTAMP, 'Admin',
        CURRENT_TIMESTAMP, 'Admin', 'WEBBL_PDF');

INSERT INTO Network.Format (code, format, directionCode, envelopeCode, contextCode, description, inttraVersion,
                            envelopeVersion, grouped, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy,
                            archiveFormatType)
VALUES ('WEBBL_ZIP', 'WEBBL', 'inbound', 'ZIP', 'publishWebBL', 'WEBBL_ZIP', '1', NULL, 0, 1, CURRENT_TIMESTAMP,
        'Admin', CURRENT_TIMESTAMP, 'Admin', 'WEBBL_ZIP');

INSERT INTO Network.Format (code, format, directionCode, envelopeCode, contextCode, description, inttraVersion,
                            envelopeVersion, grouped, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy,
                            archiveFormatType)
VALUES ('WEBBL_ZIP', 'WEBBL', 'outbound', 'ZIP', 'publishWebBL', 'WEBBL_ZIP', '1', NULL, 0, 1, CURRENT_TIMESTAMP,
        'Admin', CURRENT_TIMESTAMP, 'Admin', 'WEBBL_ZIP');