/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

/*Adjustments to Container Types flagged for Display  */


update ContainerType set groupCode = '20TD', lastModifiedDate = '2018-03-23 12:00:00' where Id = 67;
update ContainerType set groupCode = '22KD', lastModifiedDate = '2018-03-23 12:00:00' where Id = 3010;
update ContainerType set shortDescription = '20 Platform (collapsible) (22PC)', lastModifiedDate = '2018-03-23 12:00:00' where Id = 126;
update ContainerType set groupCode = '22TD', lastModifiedDate = '2018-03-23 12:00:00' where Id = 158;
update ContainerType set groupCode = '22TD', lastModifiedDate = '2018-03-23 12:00:00' where Id = 159;
update ContainerType set displayFlag = 1, lastModifiedDate = '2018-03-23 12:00:00' where Id = 2642;
update ContainerType set shortDescription = '40 Standard Dry (42G0)', lastModifiedDate = '2018-03-23 12:00:00' where Id = 831;
update ContainerType set shortDescription = '40 Reefer (non food) (42R9)', lastModifiedDate = '2018-03-23 12:00:00' where Id = 870;
update ContainerType set groupCode = 'P5GP', lastModifiedDate = '2018-03-23 12:00:00' where Id = 2815;
update ContainerType set groupCode = 'PPGP', description = '53X96 Pallet Wide Opening at One or both end', width = 8.17, lastModifiedDate = '2018-03-23 12:00:00' where Id = 2855;


/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

