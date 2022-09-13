DELIMITER $$
CREATE FUNCTION udf_getNetworkParticipantAttribute(networkParticipantId int(11), attributeName varchar(128))
    RETURNS  VARCHAR(256) READS SQL DATA
BEGIN
	DECLARE attributeValue VARCHAR(256);
    SELECT pa.value INTO attributeValue FROM Network.ParticipantAttributes pa INNER JOIN
            Network.ParticipantAttributeTypes pat ON pa.name = pat.attributeType
            WHERE pat.attributeType = attributeName AND pa.networkParticipantId = networkParticipantId
            LIMIT 1;
    RETURN attributeValue;
END$$
DELIMITER ;
