/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `PackageType` */

DROP TABLE IF EXISTS `PackageType`; 

CREATE TABLE `PackageType` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `standardName` varchar(70) NOT NULL,
  `shortName` varchar(35) NOT NULL,
  `description` varchar(256) DEFAULT NULL,
  `edifactCode` varchar(35) DEFAULT NULL, 
  `x12Code` varchar(35) DEFAULT NULL,
  `xmlCode` varchar(35) DEFAULT NULL,
  `statusCode` enum('active', 'inactive', 'sunset') DEFAULT 'active' NOT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35)  DEFAULT NULL,
  PRIMARY KEY (`Id`)
) ENGINE=InnoDB AUTO_INCREMENT=473;

/*Table structure for table `PackageTypeXref` */

DROP TABLE IF EXISTS `PackageTypeXref`;

CREATE TABLE `PackageTypeXref` (
  `packageTypeReferenceId` int(11) DEFAULT NULL,
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `type` varchar(35) DEFAULT NULL,
  `value` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  KEY `packageTypeReferenceId` (`packageTypeReferenceId`),
  CONSTRAINT `PackageTypeIdentifier_ibfk_1` FOREIGN KEY (`packageTypeReferenceId`) REFERENCES `PackageType` (`Id`)
) ENGINE=InnoDB AUTO_INCREMENT=952;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
