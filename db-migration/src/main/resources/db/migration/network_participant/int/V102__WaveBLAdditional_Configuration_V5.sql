
-- Wave BL Provider Configurations -- INT
-- Update connection URL
SET @WaveBL_InttracompanyId = 879887;
UPDATE Network.ProviderConfiguration
SET attributeValue = 'https://inttra-sandbox.stage.wavebl.com/integration/integrate3rdPartyToMyBusinessUnit'
WHERE networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
  AND attributeName = 'connectionURL';