
-- Wave BL Provider Configurations -- PROD
-- 1. Add Provider ID
SET @WaveBL_InttracompanyId = 1018100;

INSERT INTO Network.ProviderConfiguration (networkParticipantId, providerType, attributeName, attributeType,  attributeValue, multivalued, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'EBillOfLadingProvider', 'providerId', 'TEXT', 'WaveBL', 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');