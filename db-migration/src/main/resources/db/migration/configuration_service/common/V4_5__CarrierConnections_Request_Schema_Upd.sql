
-- Additional Column for Email processing.

ALTER TABLE `Network`.`CarrierConnection_Request`  ADD COLUMN connectionRuleId VARCHAR(256) AFTER active;
COMMIT;
ALTER TABLE `Network`.`CarrierConnection_Request`  ADD COLUMN notifiedByInstanceId VARCHAR(128) AFTER connectionRuleId;
COMMIT;
ALTER TABLE `Network`.`CarrierConnection_Request`  ADD COLUMN timesCarrierNotified int(4) DEFAULT 0 AFTER notifiedByInstanceId;
COMMIT;

CREATE INDEX `IDX_CarrierConnection_Request_ConnectionRuleId` ON `Network`.`CarrierConnection_Request`(connectionRuleId);
COMMIT;

CREATE INDEX `IDX_CarrierConnection_Request_notifiedByInstanceId` ON `Network`.`CarrierConnection_Request`(notifiedByInstanceId);
COMMIT;