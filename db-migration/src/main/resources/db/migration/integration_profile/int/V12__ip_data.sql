/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

-- Create Integration Profile Format and Attributes for CA2000 for OB EDIFACT Booking Request

INSERT INTO `IntegrationProfileFormat` (`Id`,`integrationProfileId`,`formatId`,`transformerName`,`active`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES (8,2,124,'JSON_to_IFTMBF',1,'2018-03-01 00:00:00','Admin','2018-03-01 00:00:00','Admin');

INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES (24,8,'fileArchivePath','[mftId]/outbound_archive/300_IFTMBF/[YYYYMMDD]/','2018-03-01 00:00:00','Admin','2018-03-01 00:00:00','Admin');
INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES (25,8,'fileDeliveryPath','[mftId]/outbound/[format]/','2018-03-01 00:00:00','Admin','2018-03-01 00:00:00','Admin');
INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES (26,8,'fileNamePattern','[ipName]_[format]_[gmtDateTime]_[randomSequence]','2018-03-01 00:00:00','Admin','2018-03-01 00:00:00','Admin');
INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES (27,8,'fileNameSuffix','txt','2018-03-01 00:00:00','Admin','2018-03-01 00:00:00','Admin');
INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES (28,8,'senderEDIId','INTTRANG2','2018-03-01 00:00:00','Admin','2018-03-01 00:00:00','Admin');
INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES (29,8,'receiverEDIId','CA2000','2018-03-01 00:00:00','Admin','2018-03-01 00:00:00','Admin');
INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES (30,8,'groupReceiverEDIId','CA2000','2018-03-01 00:00:00','Admin','2018-03-01 00:00:00','Admin');
INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES (31,8,'groupSenderEDIId','INTTRANG2','2018-03-01 00:00:00','Admin','2018-03-01 00:00:00','Admin');

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
