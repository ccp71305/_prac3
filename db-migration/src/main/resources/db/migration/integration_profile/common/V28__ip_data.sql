/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


INSERT INTO `Format` (`Id`,`code`,`format`,`directionCode`,`envelopeCode`,`contextCode`,`description`,`inttraVersion`,
`envelopeVersion`,`grouped`,`active`,
`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`, `archiveFormatType`) values 
(134,'APERAKB_D99B_OUT','APERAK','outbound',
'EDIFACT','requestBooking','APERAKB_D99B_OUT','1','D99B',0,1,
'2019-02-14 12:00:00','Admin','2019-02-14 12:00:00','Admin', null);

INSERT INTO `Format` (`Id`,`code`,`format`,`directionCode`,`envelopeCode`,`contextCode`,`description`,`inttraVersion`,
`envelopeVersion`,`grouped`,`active`,
`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`, `archiveFormatType`) values 
(135,'O_BR_XML_V_2_0_PI','IFTMBF','outbound',
'XML','requestBooking','BR2_XML_OUT_PI','2',null,0,1,
'2019-02-14 12:00:00','Admin','2019-02-14 12:00:00','Admin', null);

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;