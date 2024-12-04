-- ION-10664
-- Add new configuration for wavebl  ServiceLevelAgreementLink

SET @WaveBL_InttracompanyId = 1002762;

INSERT INTO Network.ProviderConfiguration (networkParticipantId, providerType, attributeType, attributeName, attributeValue, multivalued, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'EBillOfLadingProvider', 'TEXT', 'serviceLevelAgreementLink', 'https://knowledge.e2open.com/knowledgecenter/inttra/wp-content/uploads/Public/WaveBL%20Service%20Level%20Agreement.pdf', 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');