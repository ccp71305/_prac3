/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `ContainerType` */

DROP TABLE IF EXISTS `HSChapter`;  

CREATE TABLE `HSChapter` (
  `code` varchar(4) NOT NULL DEFAULT '',
  `description` varchar(512) NOT NULL,
  `active` boolean DEFAULT true NOT NULL ,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35)  DEFAULT NULL,
  PRIMARY KEY (`code`)
) ENGINE=InnoDB;

DROP TABLE IF EXISTS `HSSubChapter`;  

CREATE TABLE `HSSubChapter` (
  `code` varchar(8) NOT NULL DEFAULT '',
  `chapter` varchar(4) NOT NULL,  
  `description` varchar(512) NOT NULL,
  `active` boolean DEFAULT true NOT NULL ,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35)  DEFAULT NULL,
  PRIMARY KEY (`code`),
  KEY `chapter` (`chapter`),
  CONSTRAINT `HSSubChapter_ibfk_1` FOREIGN KEY (`chapter`) REFERENCES `HSChapter` (`code`)
) ENGINE=InnoDB;

DROP TABLE IF EXISTS `HSCode`;  

CREATE TABLE `HSCode` (
  `code` varchar(12) NOT NULL DEFAULT '',
  `subChapter` varchar(8) NOT NULL,  
  `chapter` varchar(4) NOT NULL,  
  `description` varchar(512) NOT NULL,
  `active` boolean DEFAULT true NOT NULL ,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35)  DEFAULT NULL,
  PRIMARY KEY (`code`),
  KEY `chapter` (`chapter`),
  KEY `subChapter` (`subChapter`),
  CONSTRAINT `HSCode_ibfk_1` FOREIGN KEY (`chapter`) REFERENCES `HSChapter` (`code`),
  CONSTRAINT `HSCode_ibfk_2` FOREIGN KEY (`subChapter`) REFERENCES `HSSubChapter` (`code`)
) ENGINE=InnoDB;


/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
