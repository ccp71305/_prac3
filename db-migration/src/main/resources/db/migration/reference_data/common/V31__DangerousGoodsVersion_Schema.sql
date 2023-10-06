/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `DangerousGoodsVersion` */

DROP TABLE IF EXISTS `DangerousGoodsVersion`;

create table `DangerousGoodsVersion`
(
    `Id`                         int auto_increment primary key,
    `imdgVersion`                varchar(8) not null comment 'Version of IMDG Regulation Reference',
    `effectiveFrom`              datetime DEFAULT NULL,
    `effectiveUntil`             datetime DEFAULT NULL,
    `createdDate`                datetime default CURRENT_TIMESTAMP null,
    `createdBy`                  varchar(35) null,
    `lastModifiedDate`           datetime default CURRENT_TIMESTAMP null,
    `lastModifiedBy`             varchar(35) null
) ENGINE = InnoDB DEFAULT CHARACTER SET = utf8 AUTO_INCREMENT = 1;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
