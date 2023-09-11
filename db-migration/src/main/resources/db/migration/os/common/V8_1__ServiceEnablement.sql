/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Create Table `OceanSchedules.ServiceEnablement` */


DROP TABLE IF EXISTS OceanSchedules.ServiceEnablement;


CREATE TABLE OceanSchedules.ServiceEnablement
(
    id                  int(11) NOT NULL AUTO_INCREMENT,
    externalServiceName varchar(50) NOT NULL,
    application         varchar(35) NOT NULL,
    enabledFlag         tinyint(1) unsigned NOT NULL DEFAULT '1',
    description         varchar(250),
    createdDate         datetime default CURRENT_TIMESTAMP NULL,
    createdBy           varchar(35) NULL,
    lastModifiedDate    datetime default CURRENT_TIMESTAMP NULL,
    lastModifiedBy      varchar(35) NULL,
    PRIMARY KEY (id)
);

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
