
-- Wave BL Provider Configurations -- TEST
-- Update connection URL
SET @WaveBL_InttracompanyId = 879888;
UPDATE Network.ProviderConfiguration
SET attributeValue = 'https://inttra-sandbox.rnd.wavebl.com/integration/integrate3rdPartyToMyBusinessUnit'
WHERE networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
AND attributeName = 'connectionURL';