-- ION-6035
-- Adding the IntegrationProfileFormatAttrType
-- deleting the existing two attributes.

DELETE FROM Network.IntegrationProfileFormatAttrType
WHERE code='replaceCharacterFrom';

DELETE FROM Network.IntegrationProfileFormatAttrType
WHERE code='replaceCharacterTo';

INSERT INTO Network.IntegrationProfileFormatAttrType
(code, envelopeCode, description, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('ansiReplaceCharacterTo', 'X12', 'ANSI replace character to', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');