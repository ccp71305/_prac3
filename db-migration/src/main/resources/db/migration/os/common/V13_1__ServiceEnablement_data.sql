/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table data for table `ServiceEnablement` */

INSERT INTO OceanSchedules.ServiceEnablement (id,externalServiceName,application,enabledFlag,description,createdDate,createdBy,lastModifiedDate,lastModifiedBy)
VALUES (2,'msc','/oceanschedules/collector',1,'Enables/Disables the OS Collector process for msc',CURRENT_TIMESTAMP,'Admin',CURRENT_TIMESTAMP,'Admin');
INSERT INTO OceanSchedules.ServiceEnablement (id,externalServiceName,application,enabledFlag,description,createdDate,createdBy,lastModifiedDate,lastModifiedBy)
VALUES (3,'cma','/oceanschedules/collector',1,'Enables/Disables the OS Collector process for cma',CURRENT_TIMESTAMP,'Admin',CURRENT_TIMESTAMP,'Admin');
INSERT INTO OceanSchedules.ServiceEnablement (id,externalServiceName,application,enabledFlag,description,createdDate,createdBy,lastModifiedDate,lastModifiedBy)
VALUES (4,'marfret','/oceanschedules/collector',1,'Enables/Disables the OS Collector process for marfret',CURRENT_TIMESTAMP,'Admin',CURRENT_TIMESTAMP,'Admin');
INSERT INTO OceanSchedules.ServiceEnablement (id,externalServiceName,application,enabledFlag,description,createdDate,createdBy,lastModifiedDate,lastModifiedBy)
VALUES (5,'zim','/oceanschedules/collector',1,'Enables/Disables the OS Collector process for zim',CURRENT_TIMESTAMP,'Admin',CURRENT_TIMESTAMP,'Admin');
INSERT INTO OceanSchedules.ServiceEnablement (id,externalServiceName,application,enabledFlag,description,createdDate,createdBy,lastModifiedDate,lastModifiedBy)
VALUES (6,'swire','/oceanschedules/collector',1,'Enables/Disables the OS Collector process for swire',CURRENT_TIMESTAMP,'Admin',CURRENT_TIMESTAMP,'Admin');
/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;