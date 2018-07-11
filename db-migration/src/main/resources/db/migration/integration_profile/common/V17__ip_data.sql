/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

-- New Integration Profile Format Attribute Types for UNA Flag, UNG Flag and Test Indicator Flag

INSERT INTO `IntegrationProfileFormatAttrType` (`code`,`envelopeCode`,`description`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('testIndicatorRequested','EDIFACT','Flag Indicating Whether the Reciepient expects a Test Indicator for this OB EDIFACT Format','2018-07-05 00:00:00','Admin','2018-07-05 00:00:00','Admin');

INSERT INTO `IntegrationProfileFormatAttrType` (`code`,`envelopeCode`,`description`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('unaRequested','EDIFACT','Flag Indicating Whether the Reciepient expects a UNA Segment for this OB EDIFACT Format','2018-07-05 00:00:00','Admin','2018-07-05 00:00:00','Admin');

INSERT INTO `IntegrationProfileFormatAttrType` (`code`,`envelopeCode`,`description`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('ungRequested','EDIFACT','Flag Indicating Whether the Reciepient expects UNG Segment(s) for this OB EDIFACT Format','2018-07-05 00:00:00','Admin','2018-07-05 00:00:00','Admin');


/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;