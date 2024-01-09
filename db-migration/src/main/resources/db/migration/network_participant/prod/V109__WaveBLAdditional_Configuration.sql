-- ION-6835
-- Separating T&C and bylaws links when registering to Wave through INTTRA

SET @WaveBL_InttracompanyId = 1018100;

UPDATE Network.ProviderConfiguration
SET attributeValue = 'https://wavebl.com/terms-and-conditions/'
WHERE networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
  AND attributeName = 'termsAndConditionsLink';


INSERT INTO Network.ProviderConfiguration (networkParticipantId, providerType, attributeType, attributeName, attributeValue, multivalued, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'EBillOfLadingProvider', 'TEXT', 'byLawsLink', 'https://docs.wavebl.com/Wave_bylaws_v2.0.html', 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');