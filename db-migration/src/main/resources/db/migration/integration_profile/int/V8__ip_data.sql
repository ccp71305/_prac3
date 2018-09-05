/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

-- New CA2000 Integration Profile Format entries for Inbound Schedules X12 and EDIFACT. 

INSERT INTO `IntegrationProfileFormat` (`Id`, `integrationProfileId`, `formatId`, `transformerName`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) 
VALUES ('6', '2', '122', 'I_SC_323_4010_V_1_0', '1', '2018-02-05 00:00:00', 'Admin', '2018-02-05 00:00:00', 'Admin');

INSERT INTO `IntegrationProfileFormat` (`Id`, `integrationProfileId`, `formatId`, `transformerName`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) 
VALUES ('7', '2', '58', 'I_SC_IFTSAI_D99B_V_1_0', '1', '2018-02-05 00:00:00', 'Admin', '2018-02-05 00:00:00', 'Admin');

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
