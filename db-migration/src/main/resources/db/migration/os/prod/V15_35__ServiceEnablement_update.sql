/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table data for table `ServiceEnablement` */

update OceanSchedules.ServiceEnablement set tokenCount =1, tokenInterval =1000 ,tokenIntervalUnit = 'MILLISECONDS' where externalServiceName = 'cma';
update OceanSchedules.ServiceEnablement set tokenCount =1, tokenInterval =340,tokenIntervalUnit = 'MILLISECONDS' where externalServiceName  = 'msc';
update OceanSchedules.ServiceEnablement set tokenCount =1, tokenInterval =15000,tokenIntervalUnit = 'MILLISECONDS' where externalServiceName  = 'marfret';
update OceanSchedules.ServiceEnablement set tokenCount =1, tokenInterval =15000,tokenIntervalUnit = 'MILLISECONDS' where externalServiceName  = 'swire';
update OceanSchedules.ServiceEnablement set tokenCount =1, tokenInterval =1500,tokenIntervalUnit = 'MILLISECONDS' where externalServiceName  = 'zim';
update OceanSchedules.ServiceEnablement set tokenCount =1, tokenInterval =15000,tokenIntervalUnit = 'MILLISECONDS' where externalServiceName  = 'sealead';
update OceanSchedules.ServiceEnablement set tokenCount =1, tokenInterval =200,tokenIntervalUnit = 'MILLISECONDS' where externalServiceName  = 'hapaglloyd';
update OceanSchedules.ServiceEnablement set tokenCount =1, tokenInterval =12000,tokenIntervalUnit = 'MILLISECONDS' where externalServiceName  = 'hmm';
update OceanSchedules.ServiceEnablement set tokenCount =1, tokenInterval =15000,tokenIntervalUnit = 'MILLISECONDS' where externalServiceName  = 'neptune';
update OceanSchedules.ServiceEnablement set tokenCount =1, tokenInterval =2000,tokenIntervalUnit = 'MILLISECONDS' where externalServiceName  = 'evergreen';


/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;