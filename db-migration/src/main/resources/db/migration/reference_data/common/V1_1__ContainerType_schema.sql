/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `ContainerType` */

DROP TABLE IF EXISTS `ContainerType`;  

CREATE TABLE `ContainerType` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `typeCode` varchar(4) NOT NULL,
  `groupCode` varchar(4) NOT NULL,
  `typeCategory` varchar(35) NOT NULL,
  `description` varchar(256)  DEFAULT NULL,
  `shortDescription` varchar(35)  DEFAULT NULL,  
  `oogFlag` tinyint(1) unsigned DEFAULT '0' NOT NULL ,
  `listHeight` varchar(35)  DEFAULT NULL,  
  `listLength` varchar(35)  DEFAULT NULL,  
  `listWidth` varchar(35)  DEFAULT NULL,  
  `spareIndicator` tinyint(1) unsigned DEFAULT '0',
  `nonStandardTypeFlag` varchar(35)  DEFAULT NULL,
  `displayFlag` tinyint(1) unsigned DEFAULT '0' NOT NULL ,
  `displayCategory` varchar(35)  DEFAULT NULL,  
  `statusCode` enum('active', 'inactive', 'sunset') DEFAULT 'active' NOT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35)  DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `typeCode` (`typeCode`) 
) ENGINE=InnoDB AUTO_INCREMENT=3014;


/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
