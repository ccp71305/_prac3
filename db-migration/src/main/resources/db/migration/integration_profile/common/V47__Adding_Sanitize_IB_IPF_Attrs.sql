INSERT INTO Network.IntegrationProfileFormatAttrType
(code, envelopeCode, description, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('sanitizeInbound', 'EDIFACT', 'Indicator to enable replacement of non ISO-8859-1 characters', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.IntegrationProfileFormatAttrType
(code, envelopeCode, description, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('replacementCharacter', 'EDIFACT', 'Replacement character for non ISO-8859-1 characters', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');