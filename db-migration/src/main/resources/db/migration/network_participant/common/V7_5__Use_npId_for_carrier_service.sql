ALTER TABLE `CarrierService`
	ADD COLUMN `carrierParticipantId` INT(11) NOT NULL AFTER `inttraCompanyId`;

UPDATE CarrierService cs
	SET cs.carrierParticipantId = (SELECT i.NetworkParticipantId FROM Identifier i WHERE `type` = "inttraCompanyId" AND `value` = cs.inttraCompanyId);

ALTER TABLE `CarrierService`
	DROP COLUMN `inttraCompanyId`;