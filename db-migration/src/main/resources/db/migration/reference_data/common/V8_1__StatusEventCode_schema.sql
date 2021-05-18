/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `StatusEventCodeClassifier` */

DROP TABLE IF EXISTS `StatusEventCodeClassifier`;

CREATE TABLE `StatusEventCodeClassifier` (
  `code` varchar(70) NOT NULL,
  `description` varchar(1024) NOT NULL,
  `active` boolean DEFAULT true NOT NULL ,
  `createdDateUtc` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDateUtc` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`code`)
) ENGINE=InnoDB;

/*Table structure for table `StatusEventCode` */

DROP TABLE IF EXISTS `StatusEventCode`; 
CREATE TABLE `StatusEventCode` (
  `eventCode` varchar(4) NOT NULL,
  `description` varchar(512) NOT NULL,
  `classifier` varchar(70) NOT NULL,
  `active` boolean DEFAULT true NOT NULL ,
  `createdDateUtc` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDateUtc` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35)  DEFAULT NULL,
  PRIMARY KEY (`eventCode`),
  constraint `StatusEventCode_ibfk_1` FOREIGN KEY (`classifier`) REFERENCES `StatusEventCodeClassifier`(`code`)
) ENGINE=InnoDB;


/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
