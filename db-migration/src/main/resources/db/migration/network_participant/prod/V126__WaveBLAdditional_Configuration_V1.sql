
-- ION-10664
-- Add new configuration for wavebl  ServiceLevelAgreementLink

SET @WaveBL_InttracompanyId = 1018100;

INSERT INTO Network.ProviderConfiguration (networkParticipantId, providerType, attributeName, attributeType,  attributeValue, multivalued, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'EBillOfLadingProvider', 'carriers', 'NETWORK_PARTICIPANT', '174', 1, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'EBillOfLadingProvider', 'carrier_custom_name_174', 'TEXT', 'PIL', 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');