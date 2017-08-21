/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `subscription_actions` */

DROP TABLE IF EXISTS `subscription_actions`;

CREATE TABLE `subscription_actions` (
  `actionId` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `subscriptionId` int(10) unsigned NOT NULL DEFAULT '0',
  `targetType` varchar(70) NOT NULL DEFAULT '0',
  `targetId` varchar(70) NOT NULL DEFAULT '0',
  PRIMARY KEY (`actionId`),
  KEY `FK1_subscriptionId` (`subscriptionId`),
  CONSTRAINT `FK1_subscriptionId` FOREIGN KEY (`subscriptionId`) REFERENCES `subscriptions` (`subscriptionId`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8;

/*Table structure for table `subscriptions` */

DROP TABLE IF EXISTS `subscriptions`;

CREATE TABLE `subscriptions` (
  `subscriptionId` int(11) unsigned NOT NULL AUTO_INCREMENT,
  `participantId` int(11) unsigned NOT NULL,
  `contextCode` varchar(70) DEFAULT NULL,
  PRIMARY KEY (`subscriptionId`),
  KEY `NetworkParticipantId` (`participantId`)
) ENGINE=InnoDB AUTO_INCREMENT=43 DEFAULT CHARSET=utf8;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
