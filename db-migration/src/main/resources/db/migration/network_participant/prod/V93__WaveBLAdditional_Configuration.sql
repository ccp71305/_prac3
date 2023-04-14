
-- Wave BL Provider Configurations -- PROD
-- 1. Add eBLPlatformType
-- 2. Add Entitlements.


SET @WaveBL_InttracompanyId = 1018100;

INSERT INTO Network.ProviderConfiguration (networkParticipantId, providerType, attributeName, attributeType,  attributeValue, multivalued, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'EBillOfLadingProvider', 'eBLPlatformType', 'TEXT', 'WaveBL', 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.Entitlement (networkParticipantId, module, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES
       ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'Network', CURRENT_TIMESTAMP , null, 'Admin', CURRENT_TIMESTAMP),
       ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @WaveBL_InttracompanyId), 'BillOfLading', CURRENT_TIMESTAMP , null, 'Admin', CURRENT_TIMESTAMP);