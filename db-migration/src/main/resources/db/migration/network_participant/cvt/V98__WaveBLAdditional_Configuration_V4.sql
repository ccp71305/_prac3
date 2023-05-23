
-- Wave BL Provider Configurations -- CVT
-- 1. Remove Gold Star Carrier from the list
SET @WaveBL_InttracompanyId = 808850;
DELETE FROM Network.ProviderConfiguration WHERE
        networkParticipantId = (SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId)
                                            AND providerType = 'EBillOfLadingProvider' AND attributeType = 'NETWORK_PARTICIPANT' AND attributeName = 'carriers'
                                            AND attributeValue = '59'; -- GOLD STAR