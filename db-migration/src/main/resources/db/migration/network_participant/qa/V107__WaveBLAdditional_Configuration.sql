SET @WaveBL_InttracompanyId = 1002762;

UPDATE Network.ProviderConfiguration
SET attributeValue = 'https://wavebl.com/terms-and-conditions/'
WHERE networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
  AND attributeName = 'termsAndConditionsLink';


INSERT INTO Network.ProviderConfiguration (networkParticipantId, providerType, attributeName, attributeType, attributeValue, multivalued, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'EBillOfLadingProvider', 'byLawsLink', 'TEXT', 'https://docs.wavebl.com/Wave_bylaws_v2.0.html', 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');