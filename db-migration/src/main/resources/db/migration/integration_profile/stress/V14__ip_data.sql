/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

update IntegrationProfileFormatAttribute set value = 'carriers/[mftId]/outbound_archive/CONTRL/[YYYYMMDD]/'
where id = 20;

update IntegrationProfileFormatAttribute set value = 'carriers/[mftId]/outbound/[format]/'
where id = 21;

update IntegrationProfileFormatAttribute set value = 'carriers/[mftId]/outbound_archive/300_IFTMBF/[YYYYMMDD]/'
where id = 24;

update IntegrationProfileFormatAttribute set value = 'carriers/[mftId]/outbound/[format]/'
where id = 25;

update IntegrationProfileFormatAttribute set value = 'customers/[mftId]/outbound_archive/315_IFTSTA/[YYYYMMDD]/'
where id = 1;

update IntegrationProfileFormatAttribute set value = 'customers/[mftId]/outbound/[format]/'
where id = 2;

update IntegrationProfileFormatAttribute set value = 'customers/[mftId]/outbound_archive/315_IFTSTA/[YYYYMMDD]/'
where id = 9;

update IntegrationProfileFormatAttribute set value = 'customers/[mftId]/outbound/'
where id = 10;


/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;