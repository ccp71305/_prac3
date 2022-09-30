DELIMITER $$
CREATE FUNCTION udf_getNetworkParticipantAddressAsString(networkParticipantId int(11))
    RETURNS VARCHAR(1024) READS SQL DATA
BEGIN
	DECLARE varAddress VARCHAR(1024);
    SELECT CONCAT_WS(', ',a.street1, a.street2, a.street3, a.city, a.subdivision, a.country, a.postalCode) INTO varAddress
    FROM Network.Address a WHERE a.networkParticipantId = networkParticipantId AND `type` = 'Primary' LIMIT 1;
    RETURN varAddress;
END$$
DELIMITER ;
