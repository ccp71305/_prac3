/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

-- New Context for Message FA

INSERT INTO `Context` (`code`,`moduleCode`,`description`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('messageFA','Pipeline','Functional Acknowledgement for Inbound Pipeline Message','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

-- New Format for CONTRL (Context added)

insert  into `Format`(`Id`,`code`,`format`,`directionCode`,`envelopeCode`,`contextCode`,`description`,`inttraVersion`,`envelopeVersion`,`grouped`,`active`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
Values (121,'O_UN_CONTRL_D99B','CONTRL','outbound','EDIFACT','messageFA','CONTRL_D99B_OUT','1.0','D99B',1,1,'2017-11-22 12:00:00','Admin','2017-11-22 12:00:00','Admin');


-- New Integration Profile Format Attribute Types for faRequested, faIntegrationProfileFormatId

INSERT INTO `IntegrationProfileFormatAttrType` (`code`,`envelopeCode`,`description`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('faRequested','null','Indicates that an FA is expected for this Format','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

INSERT INTO `IntegrationProfileFormatAttrType` (`code`,`envelopeCode`,`description`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('faIntegrationProfileFormatId','null','Indicates the IntegrationProfileFormatID to be used to manage the FA for this Format','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;