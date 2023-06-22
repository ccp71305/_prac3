
-- Wave BL Provider Configurations -- PROD
-- aliasReferenceForCarrier
SET @WaveBL_InttracompanyId = 1018100;

INSERT INTO Network.ProviderConfiguration (networkParticipantId, providerType, attributeName, attributeType, attributeValue, multivalued, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'EBillOfLadingProvider', 'aliasReferenceForCarrier', 'TEXT', '172', 1, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');
