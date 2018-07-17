/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

-- Update transformerName in CA2000 Integration Profile Format entry for Outbound EDIFACT CONTRL and add UNA, UNG and Test Indicator IPF Attributes for CONTRL. 

UPDATE	IntegrationProfileFormat
SET	transformerName = 'CONTRL_D99B_OUT'
	,lastModifiedDate = '2018-07-06 12:00:00'
	,lastModifiedBy = 'Admin'
WHERE	integrationProfileId = 2
AND	formatId = 121
;

INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (null,5,'unaRequested','Y','2018-07-06 12:00:00','Admin','2018-07-06 12:00:00','Admin');

INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (null,5,'ungRequested','Y','2018-07-06 12:00:00','Admin','2018-07-06 12:00:00','Admin');

INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (null,5,'testIndicatorRequested','Y','2018-07-06 12:00:00','Admin','2018-07-06 12:00:00','Admin');

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
