/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE = ''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS = @@UNIQUE_CHECKS, UNIQUE_CHECKS = 0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS = @@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS = 0 */;
/*!40101 SET @OLD_SQL_MODE = @@SQL_MODE, SQL_MODE = 'NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES = @@SQL_NOTES, SQL_NOTES = 0 */;
/*Table structure for table `DGSPackageType` */

DROP TABLE IF EXISTS `DGSPackageType`;

create table `DGSPackageType`
(
    Id               int auto_increment primary key,
    standardName     varchar(70)                                           null,
    shortName        varchar(35)                                           null,
    description      varchar(256)                                          not null,
    code             varchar(35)                                           null,
    edifactCode      varchar(35)                                           null,
    x12Code          varchar(35)                                           null,
    xmlCode          varchar(35)                                           null,
    statusCode       enum ('active', 'inactive') default 'active'          not null,
    type             enum ('inner', 'outer')                               not null,
    lastModifiedBy   varchar(35)                                           null,
    lastModifiedDate datetime                    default CURRENT_TIMESTAMP null
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8
  AUTO_INCREMENT = 1;
/*!40101 SET SQL_MODE = @OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS = @OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS = @OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES = @OLD_SQL_NOTES */;