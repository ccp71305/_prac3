/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `CarrierPortPair` */

DROP TABLE IF EXISTS `OceanSchedules`.`CarrierPortPair`;

CREATE TABLE `OceanSchedules`.`CarrierPortPair` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `scac` varchar(35) NOT NULL,
  `loadPortUnCode` varchar(35) NOT NULL,
  `destinationPortUnCode` varchar(35) NOT NULL,
  `supportedByCarrier` tinyint(1) unsigned NOT NULL DEFAULT '1',
  `createdDate` datetime default CURRENT_TIMESTAMP NULL,
  `createdBy` varchar(35) NULL,
  `lastModifiedDate` datetime default CURRENT_TIMESTAMP NULL,
  `lastModifiedBy` varchar(35) NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UNQ_CarrierPortPair` (`scac`,`loadPortUnCode`, `destinationPortUnCode`)
) ENGINE=InnoDB;


/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
