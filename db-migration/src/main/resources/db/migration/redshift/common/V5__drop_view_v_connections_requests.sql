-- ION-13323 - Dropping a view for connection requests as we created this view in EDW schema for mapping reports
-- Since the BIT data type isn't supported in Redshift, I converted it using a cast to UNSIGNED to ensure compatibility.

DROP VIEW IF EXISTS `redshiftetl`.`v_connections_requests`;

CREATE OR REPLACE VIEW `redshiftetl`.`carrierconnection_request` AS
SELECT
    `id`,
    `status`,
    `customerNetworkParticipantId`,
    `carrierNetworkParticipantId`,
    `loaId`,
    CAST(`sendNotification` AS UNSIGNED) AS `sendNotification`,
    `notificationEmailAddresses`,
    `auditTrailId`,
    CAST(`active` AS UNSIGNED) AS `active`,
    `connectionRuleId`,
    `notifiedByInstanceId`,
    `timesCarrierNotified`,
    `createdDate`,
    `lastModifiedDate`
FROM `Network`.`CarrierConnection_Request`;