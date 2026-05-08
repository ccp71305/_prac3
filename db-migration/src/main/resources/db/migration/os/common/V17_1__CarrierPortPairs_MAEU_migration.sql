/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Migrate MAEU from Maersk collector to WiseTech collector - update payload, remove MAEI, disable maersk service */

UPDATE `OceanSchedules`.`CarrierPortPair`
SET `requestPayload` = CONCAT('{"DischargePort":"', `destinationPortUnCode`, '","LoadPort":"', `loadPortUnCode`, '"}')
 , `lastModifiedDate` = CURRENT_TIMESTAMP
 , `lastModifiedBy` = 'Admin'
WHERE `scac` = 'MAEU';

DELETE FROM `OceanSchedules`.`CarrierPortPair`
WHERE `scac` = 'MAEI';

UPDATE `OceanSchedules`.`ServiceEnablement`
SET `enabledFlag` = 0
 , `lastModifiedDate` = CURRENT_TIMESTAMP
 , `lastModifiedBy` = 'Admin'
WHERE `externalServiceName` = 'maersk';


/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
