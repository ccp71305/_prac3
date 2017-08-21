/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Data for the table `Client` */

insert  into `Client`(`clientId`,`clientSecret`,`clientName`,`clientType`,`module`,`tokenExpiryType`,`tokenTTL`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) values ('AppianWay','UltraSecretKey','Appian Way Services','Webservice',NULL,'FixedTimeout',3600,'Active',NULL,NULL,NULL,NULL),('AppianWaySvcs','UltraSecretKey','Appian Way Services','Webservice',NULL,'FixedTimeout',3600,'Active',NULL,NULL,NULL,NULL),('oceanschedules','ossecret','Ocean Schedules API','API',NULL,'FixedTimeout',1260,'Active','2017-08-02 18:30:00','Admin','2017-08-02 18:30:00','Admin'),('odex',NULL,'ODeX','Partner',NULL,'OneTimeUse',3600,'Active','2017-07-24 18:39:01','Admin','2017-07-24 18:39:01','Admin');

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
