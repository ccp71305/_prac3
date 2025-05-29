INSERT INTO Network.IntegrationProfileFormatAttrType
(code, envelopeCode, description, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('sanitizeInbound', 'EDIFACT', 'Indicator to enable replacement of non ISO-8859-1 characters', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.IntegrationProfileFormatAttrType
(code, envelopeCode, description, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('inboundSanitizationReplacementCharacter', 'EDIFACT', 'Replacement character for non ISO-8859-1 characters', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.IntegrationProfileFormatAttrType
(code, envelopeCode, description, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('charactersToReplace', 'EDIFACT', 'Specific characters to be replaced by a configured value', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.IntegrationProfileFormatAttrType
(code, envelopeCode, description, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('replacementCharacters', 'EDIFACT', 'Values to replace configured characters', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');