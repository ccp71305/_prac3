
-- Wave BL Provider Configurations -- QA
-- Update connection URL
SET @WaveBL_InttracompanyId = 1002762;
UPDATE Network.ProviderConfiguration
SET attributeValue = 'https://inttra-sandbox.stage.wavebl.com/integration/integrate3rdPartyToMyBusinessUnit'
WHERE networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
  AND attributeName = 'connectionURL';