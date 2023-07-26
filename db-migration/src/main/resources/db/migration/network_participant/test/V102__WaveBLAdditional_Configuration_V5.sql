
-- Wave BL Provider Configurations -- TEST
-- Update connection URL
SET @WaveBL_InttracompanyId = 879888;
UPDATE Network.ProviderConfiguration
SET attributeValue = 'https://inttra-sandbox.stage.wavebl.com/integration/integrate3rdPartyToMyBusinessUnit'
WHERE networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
AND attributeName = 'connectionURL';

UPDATE Network.ProviderConfiguration
SET attributeValue = 'https://cs.wavebl.com/inttra-terms-of-conditions'
WHERE networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
AND attributeName = 'termsAndConditionsLink';

UPDATE Network.ProviderConfiguration
SET attributeValue = 'WaveBL ID'
WHERE networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
AND attributeName = 'responseIdLblName';