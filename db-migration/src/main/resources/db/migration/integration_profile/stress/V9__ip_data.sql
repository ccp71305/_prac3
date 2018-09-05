/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

-- Update transformerName in CA2000 Integration Profile Format entries for Inbound Schedules X12 and EDIFACT. 

UPDATE	IntegrationProfileFormat
SET	transformerName = 'T323_0410_IN_V1'
	,lastModifiedDate = '2018-02-26 12:00:00'
WHERE	Id = 6
AND	integrationProfileId = 2
AND	formatId = 122
;

UPDATE	IntegrationProfileFormat
SET	transformerName = 'IFTSAI_D99B_IN_V1'
	,lastModifiedDate = '2018-02-26 12:00:00'
WHERE	Id = 7
AND	integrationProfileId = 2
AND	formatId = 58
;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
