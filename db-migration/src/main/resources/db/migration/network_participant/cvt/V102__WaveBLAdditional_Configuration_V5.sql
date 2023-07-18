
-- Wave BL Provider Configurations -- CVT
-- Update connection URL
SET @WaveBL_InttracompanyId = 808850;
UPDATE Network.ProviderConfiguration
SET attributeValue = 'https://cs.wavebl.com/inttra-terms-of-conditions'
WHERE networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
AND attributeName = 'termsAndConditionsLink';