/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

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

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;