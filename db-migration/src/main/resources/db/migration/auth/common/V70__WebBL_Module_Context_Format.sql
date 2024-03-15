INSERT INTO Network.Module (code,rootPath,description,lastModifiedDate,lastModifiedBy,orderBy) VALUES
    ('WebBL','webbl','Module for Web BL Application',CURRENT_TIMESTAMP,'Admin',16);

INSERT INTO Network.Context (code,moduleCode,description,createdDate,createdBy,lastModifiedDate,lastModifiedBy) VALUES
    ('submitWebBLPDF','WebBL','Submit Web BL PDF to INTTRA',CURRENT_TIMESTAMP,'Admin',CURRENT_TIMESTAMP,'Admin');

INSERT INTO Network.Context (code,moduleCode,description,createdDate,createdBy,lastModifiedDate,lastModifiedBy) VALUES
    ('submitWebBLZIP','WebBL','Submit Web BL ZIP to INTTRA',CURRENT_TIMESTAMP,'Admin',CURRENT_TIMESTAMP,'Admin');

INSERT INTO Network.Format (code,format,directionCode,envelopeCode,contextCode,description,inttraVersion,envelopeVersion,grouped,active,createdDate,createdBy,lastModifiedDate,lastModifiedBy,archiveFormatType) VALUES
    ('WEBBL_PDF','WEBBL','inbound','PDF','submitWebBLPDF','WEBBL_PDF','1',NULL,0,1,CURRENT_TIMESTAMP,'Admin',CURRENT_TIMESTAMP,'Admin','WEBBL_PDF');

INSERT INTO Network.Context (code,moduleCode,description,createdDate,createdBy,lastModifiedDate,lastModifiedBy) VALUES
    ('publishWebBLZIP','WebBL','Publish Web BL ZIP',CURRENT_TIMESTAMP,'Admin',CURRENT_TIMESTAMP,'Admin');

INSERT INTO Network.Format (code,format,directionCode,envelopeCode,contextCode,description,inttraVersion,envelopeVersion,grouped,active,createdDate,createdBy,lastModifiedDate,lastModifiedBy,archiveFormatType) VALUES
    ('WEBBL_ZIP','WEBBL','outbound','ZIP','publishWebBLZIP','WEBBL_ZIP','1',NULL,0,1,CURRENT_TIMESTAMP,'Admin',CURRENT_TIMESTAMP,'Admin','WEBBL_ZIP');

INSERT INTO Network.Format (code,format,directionCode,envelopeCode,contextCode,description,inttraVersion,envelopeVersion,grouped,active,createdDate,createdBy,lastModifiedDate,lastModifiedBy,archiveFormatType) VALUES
    ('WEBBL_ZIP','WEBBL','inbound','ZIP','submitWebBLZIP','WEBBL_ZIP','1',NULL,0,1,CURRENT_TIMESTAMP,'Admin',CURRENT_TIMESTAMP,'Admin','WEBBL_ZIP');