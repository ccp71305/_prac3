
-- Wave BL Provider Configurations -- PROD
-- 1. Remove Gold Star Carrier from the list
SET @WaveBL_InttracompanyId = 1018100;
DELETE FROM Network.ProviderConfiguration WHERE
        networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
                                            AND providerType = 'EBillOfLadingProvider' AND attributeType = 'NETWORK_PARTICIPANT' AND attributeName = 'carriers'
                                            AND attributeValue = '180'; -- GOLD STAR