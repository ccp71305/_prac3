/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

-- Standard OB Formats for Booking Request, Note no active OB 300 

INSERT INTO `Format`(`Id`,`code`,`format`,`directionCode`,`envelopeCode`,`contextCode`,`description`,`inttraVersion`,`envelopeVersion`,`grouped`,`active`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (124,'O_BK_IFTMBF_D99B_V_2_0','IFTMBF','outbound','EDIFACT','requestBooking','IFTMBF2_D99B_OUT','2.0','D99B',0,1,'2018-03-01 12:00:00','Admin','2018-03-01 12:00:00','Admin');
INSERT INTO `Format`(`Id`,`code`,`format`,`directionCode`,`envelopeCode`,`contextCode`,`description`,`inttraVersion`,`envelopeVersion`,`grouped`,`active`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (125,'O_BR_XML_V_2_0','RequestBooking','outbound','XML','requestBooking','BR2_XML_OUT','2.0',null,0,1,'2018-03-01 12:00:00','Admin','2018-03-01 12:00:00','Admin');

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

