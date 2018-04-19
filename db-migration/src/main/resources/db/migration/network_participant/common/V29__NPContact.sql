
/*!40101 SET NAMES utf8 */;
/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

/*Table structure for table `Language` */

DROP TABLE IF EXISTS `Language`;

CREATE TABLE `Language` (
  `name` varchar(35) NOT NULL,
  `description` varchar(256)  DEFAULT NULL,
  `ISO6391Code` varchar(2)  DEFAULT NULL,
  `ISO6392Code` varchar(3)  DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35)  DEFAULT NULL,
  PRIMARY KEY (`name`)
) ENGINE=InnoDB;

/*Table structure for table `ParticipantContact` */

DROP TABLE IF EXISTS `ParticipantContact`;

CREATE TABLE `ParticipantContact` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `networkParticipantId` int(11) NOT NULL,
  `firstName` varchar(70) NOT NULL,
  `surname` varchar(70) NOT NULL,
  `emailAddress` varchar(256) DEFAULT NULL,
  `primaryPhone` varchar(256)  DEFAULT NULL,
  `mobilePhone` varchar(256)  DEFAULT NULL,
  `fax` varchar(256)  DEFAULT NULL,
  `position` varchar(35)  DEFAULT NULL,
  `department` varchar(35)  DEFAULT NULL,
  `preferredLanguage` varchar(35)  DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35)  DEFAULT NULL,
  PRIMARY KEY (`Id`),
  UNIQUE KEY `networkParticipantId` (`networkParticipantId`),
  FOREIGN KEY (`networkParticipantId`) REFERENCES `NetworkParticipant` (`Id`),
  FOREIGN KEY (`preferredLanguage`) REFERENCES `Language` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=1;

INSERT INTO `Language`(`name`,`description`,`ISO6391Code`,`ISO6392Code`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('English','English','en','eng','2018-04-19 12:00:00','Admin');
INSERT INTO `Language`(`name`,`description`,`ISO6391Code`,`ISO6392Code`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('Hindi','Hindi','hi','hin','2018-04-19 12:00:00','Admin');
INSERT INTO `Language`(`name`,`description`,`ISO6391Code`,`ISO6392Code`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('Chinese','Chinese','zh','chi','2018-04-19 12:00:00','Admin');
INSERT INTO `Language`(`name`,`description`,`ISO6391Code`,`ISO6392Code`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('Portuguese','Portuguese','pt','por','2018-04-19 12:00:00','Admin');
INSERT INTO `Language`(`name`,`description`,`ISO6391Code`,`ISO6392Code`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('Spanish','Spanish - Castilian','es','spa','2018-04-19 12:00:00','Admin');
INSERT INTO `Language`(`name`,`description`,`ISO6391Code`,`ISO6392Code`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('French','French','fr','fre','2018-04-19 12:00:00','Admin');

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
