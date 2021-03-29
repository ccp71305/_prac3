USE ContainerEvent;
DROP FUNCTION IF EXISTS ContainerEvent.incrementOutboundThreshold;
DELIMITER $$
CREATE FUNCTION incrementOutboundThreshold (integrationProfileFormatId INT)
RETURNS INT
BEGIN
	SET @cnt = NULL;
	SELECT transactionCount
	INTO @cnt
	FROM ContainerEvent.OutboundThreshold AS obt
	WHERE obt.integrationProfileFormatId = integrationProfileFormatId;
	IF @cnt IS NULL THEN
		INSERT INTO ContainerEvent.OutboundThreshold VALUES (integrationProfileFormatId, 0, 0, 0, 0 );
	END IF;

	SET @cnt = 0;
	UPDATE ContainerEvent.OutboundThreshold AS obt
	SET transactionCount = (@cnt := transactionCount + 1)
	WHERE obt.integrationProfileFormatId = integrationProfileFormatId;

	RETURN @cnt;
END $$

DELIMITER ;
