
-- Wave BL Provider Configurations -- PROD
-- 1. connectionURL
-- 2. responseIdLblName
SET @WaveBL_InttracompanyId = 1018100;

INSERT INTO Network.ProviderConfiguration (networkParticipantId, providerType, attributeName, attributeType, attributeValue, multivalued, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'EBillOfLadingProvider', 'connectionURL', 'TEXT', 'https://wavebl.com/secured/integrate3rdPartyToMyBusinessUnit', 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'EBillOfLadingProvider', 'responseIdLblName', 'TEXT', 'Wave Business Unit ID', 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');
