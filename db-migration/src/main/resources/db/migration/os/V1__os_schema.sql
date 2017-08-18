/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `ScheduleCutoffOffset` */

DROP TABLE IF EXISTS `ScheduleCutoffOffset`;

CREATE TABLE `ScheduleCutoffOffset` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `scac` varchar(35) NOT NULL,
  `unloc` varchar(35) NOT NULL,
  `terminalCutoff` int(11) NOT NULL,
  PRIMARY KEY (`Id`),
  UNIQUE KEY `CutoffOffset_comp_loc_idx` (`scac`,`unloc`)
) ENGINE=InnoDB AUTO_INCREMENT=4018 DEFAULT CHARSET=utf8mb4_unicode_ci;

/*Table structure for table `ScheduleRecentSearch` */

DROP TABLE IF EXISTS `ScheduleRecentSearch`;

CREATE TABLE `ScheduleRecentSearch` (
  `userId` int(11) NOT NULL,
  `searchType` varchar(35) NOT NULL DEFAULT '',
  `recentSearchJson` mediumtext,
  `lastModifiedTimestamp` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`userId`,`searchType`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4_unicode_ci;

/*Table structure for table `ScheduleUserData` */

DROP TABLE IF EXISTS `ScheduleUserData`;

CREATE TABLE `ScheduleUserData` (
  `userId` int(11) NOT NULL,
  `userDataType` varchar(35) NOT NULL DEFAULT '',
  `content` mediumtext NOT NULL,
  `lastModifiedTimestamp` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`userId`,`userDataType`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4_unicode_ci;

/*Table structure for table `ScheduleVesselDetails` */

DROP TABLE IF EXISTS `ScheduleVesselDetails`;

CREATE TABLE `ScheduleVesselDetails` (
  `vesselName` varchar(50) DEFAULT NULL,
  `imoNumber` varchar(7) CHARACTER SET utf8 NOT NULL DEFAULT '',
  `operator` varchar(50) DEFAULT NULL,
  `callSign` varchar(13) DEFAULT NULL,
  `flagName` varchar(50) CHARACTER SET utf8 DEFAULT NULL,
  `yearBuilt` varchar(4) DEFAULT NULL,
  `groupBeneficialOwner` varchar(50) DEFAULT NULL,
  `teuCount` int(11) DEFAULT NULL,
  `grossTonnage` int(11) DEFAULT NULL,
  `length` decimal(6,3) DEFAULT NULL,
  `breadth` decimal(6,3) DEFAULT NULL,
  `registeredOwner` varchar(50) DEFAULT NULL,
  `vesselStatus` varchar(255) DEFAULT NULL,
  `vesselStatusDate` varchar(8) CHARACTER SET utf8 DEFAULT NULL,
  `previousVesselName` varchar(50) DEFAULT NULL,
  `vesselTypeGroup` varchar(60) DEFAULT NULL,
  `registryPort` varchar(50) DEFAULT NULL,
  `draught` decimal(6,3) DEFAULT NULL,
  PRIMARY KEY (`imoNumber`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4_unicode_ci;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
