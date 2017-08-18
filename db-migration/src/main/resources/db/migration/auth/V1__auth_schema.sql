/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `Client` */

DROP TABLE IF EXISTS `Client`;

CREATE TABLE `Client` (
  `clientId` varchar(256) NOT NULL DEFAULT '',
  `clientSecret` varchar(256) DEFAULT NULL,
  `clientName` varchar(256) DEFAULT NULL,
  `clientType` varchar(35) DEFAULT NULL,
  `module` varchar(70) DEFAULT NULL COMMENT '	',
  `tokenExpiryType` varchar(35) DEFAULT NULL,
  `tokenTTL` int(11) DEFAULT NULL,
  `status` varchar(35) DEFAULT NULL,
  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `createdBy` varchar(35) DEFAULT NULL,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`clientId`),
  KEY `code_idx` (`module`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4_unicode_ci;

/*Table structure for table `Token` */

DROP TABLE IF EXISTS `Token`;

CREATE TABLE `Token` (
  `accessToken` varchar(256) NOT NULL DEFAULT '',
  `clientId` varchar(256) DEFAULT NULL,
  `userId` int(11) DEFAULT NULL,
  `grantType` varchar(35) DEFAULT NULL,
  `tokenExpiryType` varchar(35) DEFAULT NULL,
  `tokenTTL` int(11) DEFAULT NULL,
  `tokenGeneratedUtc` datetime DEFAULT NULL,
  `tokenLastAccessUtc` datetime DEFAULT NULL,
  `userDetails` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`accessToken`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4_unicode_ci;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
