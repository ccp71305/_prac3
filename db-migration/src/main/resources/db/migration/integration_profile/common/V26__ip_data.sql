/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

INSERT INTO `IntegrationProfile` (`networkParticipantId`,`name`,`integrationProtocolCode`,`status`,`createdDate`,`createdBy`,
`lastModifiedDate`,`lastModifiedBy`) VALUES (null,'CFast_UI_Submission','mftFTP','Active','2018-11-30 12:00:00','Admin','2018-11-30 12:00:00','Admin');


INSERT INTO `IntegrationProfileAttribute` (`integrationProfileId`,`integrationProfileAttrTypeCode`,
`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) VALUES (
(select Id from Network.IntegrationProfile where name = 'CFast_UI_Submission'),'mftId','CFast_UI_Submission',
'2018-11-30 12:00:00','Admin','2018-11-30 12:00:00','Admin');

INSERT INTO `IntegrationProfileFormat` (`integrationProfileId`,`formatId`,`transformerName`,`active`,`createdDate`,`createdBy`,
`lastModifiedDate`,`lastModifiedBy`) VALUES (
(select Id from Network.IntegrationProfile where name = 'CFast_UI_Submission'),
131,null,1,'2018-11-30 12:00:00','Admin','2018-11-30 12:00:00','Admin');


INSERT INTO `IntegrationProfileFormat` (`integrationProfileId`,`formatId`,`transformerName`,`active`,`createdDate`,`createdBy`,
`lastModifiedDate`,`lastModifiedBy`) VALUES (
(select Id from Network.IntegrationProfile where name = 'CFast_UI_Submission'),
132,null,1,'2018-11-30 12:00:00','Admin','2018-11-30 12:00:00','Admin');


/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;


