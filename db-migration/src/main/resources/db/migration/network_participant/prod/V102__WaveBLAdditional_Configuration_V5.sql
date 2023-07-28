
-- Wave BL Provider Configurations -- PROD
-- Update connection URL
SET @WaveBL_InttracompanyId = 1018100;
UPDATE Network.ProviderConfiguration
SET attributeValue = 'https://cs.wavebl.com/inttra-terms-of-conditions'
WHERE networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
AND attributeName = 'termsAndConditionsLink';

UPDATE Network.ProviderConfiguration
SET attributeValue = 'WaveBL ID'
WHERE networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
AND attributeName = 'responseIdLblName';