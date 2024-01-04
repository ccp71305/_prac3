DELIMITER $$

DROP FUNCTION IF EXISTS udf_getNetworkParticipantRootParent $$

CREATE FUNCTION udf_getNetworkParticipantRootParent(networkParticipantId int(11))
    RETURNS  INT(11) READS SQL DATA
BEGIN
	DECLARE rootParentNetworkParticipantId INT(11);
		-- When parameter is child
    SELECT parentNetworkParticipantId INTO rootParentNetworkParticipantId FROM Network.V_NetworkParticipant_Hierarchy vnph
    WHERE vnph.childNetworkParticipantId = networkParticipantId ORDER BY vnph.companyLevel DESC LIMIT 1;

    IF rootParentNetworkParticipantId IS NULL THEN
        SET rootParentNetworkParticipantId = (SELECT parentNetworkParticipantId FROM Network.V_NetworkParticipant_Hierarchy vnph2
                                              WHERE vnph2.parentNetworkParticipantId = networkParticipantId ORDER BY vnph2.companyLevel DESC LIMIT 1);
    END IF;
    RETURN rootParentNetworkParticipantId;
END$$
DELIMITER ;