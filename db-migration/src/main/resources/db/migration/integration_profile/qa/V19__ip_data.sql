/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--  Add EDI Sender ID and EDI Receiver ID IPF Attributes for CONTRL IPF for CA2000. 

INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (null,5,'senderEDIId','INTTRA','2018-07-11 12:00:00','Admin','2018-07-11 12:00:00','Admin');

INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (null,5,'receiverEDIId','CA2000','2018-07-11 12:00:00','Admin','2018-07-11 12:00:00','Admin');


/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
