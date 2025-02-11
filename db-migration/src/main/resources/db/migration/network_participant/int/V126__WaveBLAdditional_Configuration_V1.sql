
-- Wave BL Provider Configurations -- INT
-- Update connection URL
SET @WaveBL_InttracompanyId = 879887;
UPDATE Network.ProviderConfiguration
SET attributeValue = 'https://inttra-sandbox.rnd.wavebl.com/integration/integrate3rdPartyToMyBusinessUnit'
WHERE networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
AND attributeName = 'connectionURL';

INSERT INTO Network.ProviderConfiguration (networkParticipantId, providerType, attributeName, attributeType,  attributeValue, multivalued, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'EBillOfLadingProvider', 'carriers', 'NETWORK_PARTICIPANT', '174', 1, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'EBillOfLadingProvider', 'carrier_custom_name_174', 'TEXT', 'PIL', 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');
