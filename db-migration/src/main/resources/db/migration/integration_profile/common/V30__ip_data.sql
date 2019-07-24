
/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

-- Correct format definitions for certain message formats

update Format set format = 'IFTSTA' where Id = 53 and format = 'Status';

update Format set format = 'IFTSAI' where Id = 65 and format = 'CSVSched';

update Format set format = 'IFTSAI' where Id = 60 and format = 'FFSailingSched';

update Format set format = 'IFTSAI' where Id = 59 and format = 'SailingSchedule';

update Format set format = 'IFTSAI' where Id = 62 and format = 'SailingSchedule';

update Format set format = 'IFTMBF' where Id = 79 and format = 'FFConf';


INSERT INTO `Module` (`code`,`rootPath`,`description`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES ('ShippingInstruction','shippinginstruction','moduleCode','2019-07-24 12:00:00','Admin');

INSERT INTO `Context` (`code`,`moduleCode`,`description`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES ('submitShippingInstruction','ShippingInstruction','Submit SI To Carrier','2019-07-24 12:00:00','Admin','2019-07-24 12:00:00','Admin');

INSERT INTO `Format` (`Id`,`code`,`format`,`directionCode`,`envelopeCode`,`contextCode`,`description`,`inttraVersion`,
`envelopeVersion`,`grouped`,`active`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`, `archiveFormatType`) 
values (138,'O_SI_XML_V_2_0_PI','IFTMIN','outbound','XML','submitShippingInstruction','SI_XML_OUT_PI','2',null,0,1,
'2019-07-24 12:00:00','Admin','2019-07-24 12:00:00','Admin', null); 

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
