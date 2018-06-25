/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

DROP TABLE IF EXISTS `UserCompany`;

CREATE TABLE `UserCompany` (
  `id` int(40) NOT NULL AUTO_INCREMENT,
  `userId` INT(11) NOT NULL,
  `inttraCompanyId` int(11) NOT NULL,
  `preferred` boolean NOT NULL default false,
  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY (`userId`, `inttraCompanyId`)
) ENGINE=InnoDB;

INSERT INTO `UserCompany` (userId, inttraCompanyId, preferred, lastModifiedBy)
  select u.userId, (select i.value from Identifier i where i.type='inttraCompanyId' and i.networkParticipantId = u.networkParticipantId), true, 'Admin'
  from Network.User u where u.networkParticipantId is not null;

ALTER TABLE `UserRole` ADD COLUMN inttraCompanyId varchar(25) NULL after userId;
UPDATE UserRole ur INNER JOIN UserCompany uc ON ur.userId = uc.userId SET ur.inttraCompanyId = uc.inttraCompanyId;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;